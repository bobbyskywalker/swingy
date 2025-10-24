UPDATE players
SET
    level = ?,
    current_xp = ?,
    required_xp = ?,
    attack = ?,
    defense = ?,
    hitpoints = ?,
    weapon_eq = ?,
    armor_eq = ?,
    helm_eq = ?,
    name = ?,
    archetype = ?,
    pos_x = ?,
    pos_y = ?
WHERE id = ?;