def validate_pin(pin: str) -> bool:
    """
    Validates that a PIN is exactly 4 numeric digits.
    """
    if not pin:
        return False
    pin_str = str(pin).strip()
    return len(pin_str) == 4 and pin_str.isdigit()

def is_valid_phone(phone: str) -> bool:
    """
    Validates optional phone number format.
    """
    if not phone:
        return True  # Phone is optional in SmartGrocery
    cleaned = phone.strip().replace(" ", "").replace("-", "")
    return cleaned.isdigit() and len(cleaned) >= 7 and len(cleaned) <= 15
