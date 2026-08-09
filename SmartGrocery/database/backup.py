import os
import subprocess
import datetime
import logging
from config import Config

logger = logging.getLogger(__name__)

def generate_pg_backup(output_dir="database/backups"):
    """
    Generates a PostgreSQL database dump using pg_dump into the specified folder.
    Returns the backup filepath if successful.
    """
    if not os.path.exists(output_dir):
        os.makedirs(output_dir, exist_ok=True)

    timestamp = datetime.datetime.now().strftime("%Y%m%d_%H%M%S")
    filename = f"smartgrocery_backup_{timestamp}.sql"
    filepath = os.path.join(output_dir, filename)

    host = os.environ.get("DB_HOST", Config.DB_HOST)
    port = str(os.environ.get("DB_PORT", Config.DB_PORT))
    dbname = os.environ.get("DB_NAME", Config.DB_NAME)
    user = os.environ.get("DB_USER", Config.DB_USER)
    password = os.environ.get("DB_PASSWORD", Config.DB_PASSWORD)

    env = os.environ.copy()
    env["PGPASSWORD"] = password

    cmd = [
        "pg_dump",
        "-h", host,
        "-p", port,
        "-U", user,
        "-d", dbname,
        "-f", filepath
    ]

    try:
        subprocess.run(cmd, env=env, check=True)
        logger.info(f"Database backup created at {filepath}")
        return filepath
    except Exception as e:
        logger.error(f"Failed to generate PostgreSQL backup: {e}")
        return None
