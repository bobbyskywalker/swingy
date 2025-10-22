SELECT gs.id, int p.name, p.archetype, p."level", p.current_xp, p.required_xp,
       p.defense, p.attack, p.hitpoints, p.armor_eq, p.helm_eq, p.weapon_eq,
       p.pos_x, p.pos_y, m."size"
FROM game_states gs
         LEFT JOIN players p on p.id = gs.id
         LEFT JOIN maps m on m.id = gs.id
WHERE gs.id = ?