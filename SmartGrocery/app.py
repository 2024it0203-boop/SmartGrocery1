import os
import logging
from flask import Flask, redirect, url_for, session
from config import Config
from database.db import init_db
from modules.login.login import login_bp

# Configure logging
logging.basicConfig(level=logging.INFO, format='%(asctime)s [%(levelname)s] %(name)s: %(message)s')
logger = logging.getLogger(__name__)

def create_app():
    """
    Application Factory for SmartGrocery Flask Application.
    """
    app = Flask(
        __name__,
        template_folder=".",
        static_folder="static"
    )

    # Load configuration
    app.config.from_object(Config)

    # Initialize shared database schema
    try:
        init_db(app)
    except Exception as e:
        logger.warning(f"Database initialization warning: {e}")

    # Register Module Flask Blueprints
    app.register_blueprint(login_bp)

    # Root route: redirect based on session authentication
    @app.route("/")
    def root():
        if "user_id" in session:
            # When Dashboard module is implemented, redirect to dashboard.
            # Currently in Login-only development phase:
            return redirect(url_for("login.login_page"))
        return redirect(url_for("login.login_page"))

    return app

app = create_app()

if __name__ == "__main__":
    host = os.environ.get("FLASK_RUN_HOST", "0.0.0.0")
    port = int(os.environ.get("FLASK_RUN_PORT", "5000"))
    app.run(host=host, port=port, debug=Config.DEBUG)
