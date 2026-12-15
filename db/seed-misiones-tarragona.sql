-- Misiones de prueba en la zona de Cambrils, Salou, Tarragona y Reus.
-- Las coordenadas son aproximadas (centro de la zona o de la calle).
-- Se puede ejecutar varias veces: si una misión ya existe, no la duplica.
--
-- Cargar:
--   psql -d filmabro_backend -U jordimm86hotmail.com -f ~/Development/filmabro-backend/db/seed-misiones-tarragona.sql

INSERT INTO missions (
  id, requester_id, type, title, mission_description,
  latitude, longitude, label, reward, product_budget, deadline,
  urgency, requires_photo, requires_video, requires_video_call,
  status, created_at, updated_at
) VALUES
-- Cómprame: té verde en Cambrils
('a0000000-0000-0000-0000-000000000001', '22222222-2222-2222-2222-222222222222',
 'BUY_IT', 'Té verde Sencha',
 'Cómprame un té verde Sencha en una tienda del centro. Si no tienen ese, escríbeme antes de coger otro.',
 41.0683, 1.0598, 'Centro de Cambrils', 6.00, 12.00, now() + interval '6 hours',
 'URGENT', true, false, false, 'PUBLISHED', now(), now()),

-- Cómprame: lotería en Cambrils
('a0000000-0000-0000-0000-000000000002', '22222222-2222-2222-2222-222222222222',
 'BUY_IT', 'Décimo de lotería',
 'Cómprame un décimo en la administración del centro. Mándame foto del número antes de pagar.',
 41.0690, 1.0570, 'Administración de lotería, Cambrils', 5.00, 20.00, now() + interval '1 day',
 'NORMAL', true, false, false, 'PUBLISHED', now(), now()),

-- Recógelo: zapatillas en Reus
('a0000000-0000-0000-0000-000000000003', '22222222-2222-2222-2222-222222222222',
 'PICK_IT_UP', 'Recoger zapatillas Adidas en Bikila',
 'Tengo unas Adidas reservadas a mi nombre en Bikila. Recógelas y te digo dónde quedamos.',
 41.1549, 1.1066, 'Bikila, Reus', 8.00, NULL, now() + interval '1 day',
 'NORMAL', true, false, false, 'PUBLISHED', now(), now()),

-- Recógelo: paquete de Reus a Salou
('a0000000-0000-0000-0000-000000000004', '22222222-2222-2222-2222-222222222222',
 'PICK_IT_UP', 'Llevar un paquete de Reus a Salou',
 'Paquete pequeño, cabe en una mochila. Se recoge en el centro de Reus y se entrega en el paseo de Salou.',
 41.1560, 1.1080, 'Centro de Reus', 10.00, NULL, now() + interval '2 days',
 'NORMAL', true, false, false, 'PUBLISHED', now(), now()),

-- Enséñamelo: playa de Salou
('a0000000-0000-0000-0000-000000000005', '22222222-2222-2222-2222-222222222222',
 'SHOW_ME', '¿Hay mucha gente en la playa de Llevant?',
 'Quiero saber si vale la pena bajar ahora. Un vídeo corto de la arena y el agua.',
 41.0742, 1.1408, 'Platja de Llevant, Salou', 4.00, NULL, NULL,
 'URGENT', false, true, false, 'PUBLISHED', now(), now()),

-- Enséñamelo: playa del Miracle, Tarragona, por videollamada
('a0000000-0000-0000-0000-000000000006', '22222222-2222-2222-2222-222222222222',
 'SHOW_ME', '¿Cómo está el mar en el Miracle?',
 'Videollamada de 2 minutos para ver si hay olas y medusas.',
 41.1131, 1.2600, 'Platja del Miracle, Tarragona', 6.00, NULL, NULL,
 'NORMAL', false, false, true, 'PUBLISHED', now(), now()),

-- Compruébalo: cola en el mercado de Tarragona
('a0000000-0000-0000-0000-000000000007', '22222222-2222-2222-2222-222222222222',
 'CHECK_IT', '¿Hay cola en la pescadería del Mercat Central?',
 'Dime cuánta gente hay y si les queda dorada.',
 41.1186, 1.2510, 'Mercat Central, Tarragona', 3.00, NULL, now() + interval '3 hours',
 'URGENT', true, false, false, 'PUBLISHED', now(), now()),

-- Encuéntralo: llaves perdidas en El Corte Inglés de Tarragona
('a0000000-0000-0000-0000-000000000008', '22222222-2222-2222-2222-222222222222',
 'FIND_IT', 'Llaves perdidas en El Corte Inglés',
 'Llavero rojo con tres llaves. Creo que se me cayeron en la planta de deportes o en el parking.',
 41.1205, 1.2440, 'El Corte Inglés, Tarragona', 15.00, NULL, NULL,
 'NORMAL', true, false, false, 'PUBLISHED', now(), now())

ON CONFLICT (id) DO NOTHING;
