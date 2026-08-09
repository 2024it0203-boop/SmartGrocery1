import os
import logging
from config import Config

logger = logging.getLogger(__name__)

# Primary PostgreSQL driver
try:
    import psycopg2
    from psycopg2.extras import RealDictCursor
    PSYCOPG2_AVAILABLE = True
except ImportError:
    PSYCOPG2_AVAILABLE = False
    logger.warning("psycopg2 is not installed. Install via pip install psycopg2-binary")


def get_db_connection():
    """
    Creates and returns a PostgreSQL connection using environment variables or Config.
    """
    if not PSYCOPG2_AVAILABLE:
        raise RuntimeError("psycopg2 driver is required for PostgreSQL database access.")

    connection = psycopg2.connect(
        host=os.environ.get("DB_HOST", Config.DB_HOST),
        port=int(os.environ.get("DB_PORT", Config.DB_PORT)),
        dbname=os.environ.get("DB_NAME", Config.DB_NAME),
        user=os.environ.get("DB_USER", Config.DB_USER),
        password=os.environ.get("DB_PASSWORD", Config.DB_PASSWORD),
        cursor_factory=RealDictCursor
    )
    return connection


def execute_query(sql: str, params=None, fetch_all: bool = False, fetch_one: bool = False, commit: bool = False):
    """
    Executes a parameterized SQL query on PostgreSQL safely.
    Prevents SQL injection using parameterized queries (%s placeholders).
    """
    conn = get_db_connection()
    cursor = conn.cursor()
    result = None

    try:
        cursor.execute(sql, params or ())

        if commit:
            conn.commit()

        if fetch_all:
            rows = cursor.fetchall()
            result = [dict(row) for row in rows]
        elif fetch_one:
            row = cursor.fetchone()
            result = dict(row) if row else None
        elif cursor.description:
            rows = cursor.fetchall()
            result = [dict(row) for row in rows]

    except Exception as e:
        conn.rollback()
        logger.error(f"Database query error: {e}")
        raise e
    finally:
        cursor.close()
        conn.close()

    return result


def init_db(app=None):
    """
    Initializes database schemas and seeds initial data (e.g. users table).
    Loads SQL files such as modules/login/login.sql.
    """
    sql_path = os.path.join(os.path.dirname(__file__), "..", "modules", "login", "login.sql")
    if os.path.exists(sql_path):
        with open(sql_path, "r", encoding="utf-8") as f:
            sql_script = f.read()

        try:
            conn = get_db_connection()
            cursor = conn.cursor()
            cursor.execute(sql_script)
            conn.commit()
            cursor.close()
            conn.close()
            logger.info("Database initialized successfully with login.sql schema.")
        except Exception as e:
            logger.warning(f"Could not automatically initialize PostgreSQL tables: {e}")
