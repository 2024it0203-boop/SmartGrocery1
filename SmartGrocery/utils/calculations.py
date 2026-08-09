def calculate_total(items):
    """
    Calculates total sum of items or transaction amounts.
    """
    if not items:
        return 0.0
    return sum(float(x.get("amount", 0.0)) if isinstance(x, dict) else float(x) for x in items)

def calculate_balance(total_credit: float, total_paid: float) -> float:
    """
    Calculates remaining balance = total credit - total paid.
    """
    return round(float(total_credit) - float(total_paid), 2)
