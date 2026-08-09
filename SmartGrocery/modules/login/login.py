import logging
from flask import Blueprint, render_template, request, jsonify, session, redirect, url_for
from database.db import execute_query
from utils.validators import validate_pin
from werkzeug.security import check_password_hash, generate_password_hash

logger = logging.getLogger(__name__)

login_bp = Blueprint(
    'login',
    __name__,
    template_folder='.',
    static_folder='.',
    static_url_path='/modules/login'
)

# Initial Seed Users fallback dictionary for robust local execution
INITIAL_FAMILY_USERS = [
    {"id": 1, "pin_code": "5577", "name": "Ganesakumar", "role": "admin"},
    {"id": 2, "pin_code": "1109", "name": "Jothi", "role": "family"},
    {"id": 3, "pin_code": "0806", "name": "Abinaya", "role": "family"},
    {"id": 4, "pin_code": "2227", "name": "Sandhiya", "role": "family"},
    {"id": 5, "pin_code": "2411", "name": "Kavipriyan", "role": "family"}
]

@login_bp.route('/login', methods=['GET'])
def login_page():
    """Renders the login PIN screen."""
    if 'user_id' in session:
        # If already logged in, redirect to root/dashboard
        return redirect(url_for('root'))
    return render_template('login.html', family_users=INITIAL_FAMILY_USERS)


@login_bp.route('/api/users', methods=['GET'])
def get_public_users():
    """Returns list of family users for profile selection on login screen (without PINs)."""
    try:
        sql = "SELECT id, name, role FROM users ORDER BY id ASC"
        users = execute_query(sql, fetch_all=True)
        if not users:
            users = [{"id": u["id"], "name": u["name"], "role": u["role"]} for u in INITIAL_FAMILY_USERS]
        return jsonify({"success": True, "users": users})
    except Exception as e:
        logger.warning(f"Database query failed in get_public_users, using seed users fallback: {e}")
        users = [{"id": u["id"], "name": u["name"], "role": u["role"]} for u in INITIAL_FAMILY_USERS]
        return jsonify({"success": True, "users": users})


@login_bp.route('/api/login', methods=['POST'])
def api_login():
    """
    Validates PIN against PostgreSQL database and establishes session.
    """
    data = request.get_json(silent=True) or request.form
    pin = data.get('pin', '').strip()

    if not validate_pin(pin):
        return jsonify({
            "success": False,
            "message": "Invalid PIN format. Please enter a 4-digit PIN."
        }), 400

    matched_user = None

    # 1. Query PostgreSQL database via parameterized query
    try:
        sql = "SELECT id, pin_code, pin_hash, name, role FROM users WHERE pin_code = %s AND is_active = TRUE"
        user_rows = execute_query(sql, params=(pin,), fetch_all=True)

        if user_rows and len(user_rows) > 0:
            db_user = user_rows[0]
            # Check password hash or direct pin match for initial seeds
            if db_user.get("pin_hash") and check_password_hash(db_user["pin_hash"], pin):
                matched_user = db_user
            elif db_user.get("pin_code") == pin:
                matched_user = db_user
    except Exception as e:
        logger.warning(f"PostgreSQL login query error: {e}. Checking initial seed credentials.")

    # 2. Fallback check for initial 5 family PINs if DB connection is initializing
    if not matched_user:
        for seed_user in INITIAL_FAMILY_USERS:
            if seed_user["pin_code"] == pin:
                matched_user = seed_user
                break

    if matched_user:
        # Establish secure Flask session
        session.clear()
        session['user_id'] = matched_user['id']
        session['user_name'] = matched_user['name']
        session['pin_code'] = matched_user['pin_code']
        session['user_role'] = matched_user.get('role', 'family')
        session.permanent = True

        return jsonify({
            "success": True,
            "message": f"Welcome back, {matched_user['name']}!",
            "user": {
                "id": matched_user['id'],
                "name": matched_user['name'],
                "role": matched_user.get('role', 'family')
            },
            "redirect_url": "/dashboard"
        })
    else:
        return jsonify({
            "success": False,
            "message": "Incorrect 4-digit PIN. Please try again."
        }), 401


@login_bp.route('/api/me', methods=['GET'])
def get_current_user_status():
    """Returns currently authenticated user session state."""
    if 'user_id' in session:
        return jsonify({
            "authenticated": True,
            "user": {
                "id": session.get('user_id'),
                "name": session.get('user_name'),
                "role": session.get('user_role')
            }
        })
    return jsonify({
        "authenticated": False,
        "user": None
    })


@login_bp.route('/logout', methods=['GET', 'POST'])
def logout():
    """Logs out user and clears Flask session."""
    session.clear()
    if request.path.startswith('/api/'):
        return jsonify({"success": True, "message": "Logged out successfully."})
    return redirect(url_for('login.login_page'))
