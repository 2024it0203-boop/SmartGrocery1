from functools import wraps
from flask import session, redirect, url_for, jsonify, request

def get_current_user():
    """
    Returns dict of currently logged in user from session or None.
    """
    if "user_id" in session:
        return {
            "id": session.get("user_id"),
            "name": session.get("user_name"),
            "pin_code": session.get("pin_code"),
            "role": session.get("user_role", "family")
        }
    return None

def login_required(f):
    """
    Decorator to ensure user is logged in before accessing a Flask route.
    """
    @wraps(f)
    def decorated_function(*args, **kwargs):
        if "user_id" not in session:
            if request.path.startswith("/api/"):
                return jsonify({"error": "Unauthorized", "authenticated": False}), 401
            return redirect(url_for("login.login_page"))
        return f(*args, **kwargs)
    return decorated_function
