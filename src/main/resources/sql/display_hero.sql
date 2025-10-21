SELECT gs.id, p.name, p.archetype, p."level"
FROM game_states gs
         LEFT JOIN players p on p.id = gs.id
ORDER BY gs.id
