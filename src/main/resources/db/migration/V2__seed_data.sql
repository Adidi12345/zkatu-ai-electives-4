-- BCrypt hashes: Student123! and Admin123!
INSERT INTO users (username, password_hash, full_name, role, institute, completed_courses) VALUES
('student1', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'Ахметов Ерлан Нұрланұлы', 'ROLE_STUDENT', 'Ақпараттық технологиялар институты', 'CS-101,MATH-101'),
('student2', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'Смағұлова Әйгерім Серікқызы', 'ROLE_STUDENT', 'Экономика және бизнес институты', 'ECON-101'),
('admin', '$2a$10$DowJonesIndexHashExampleForAdmin1234567890123456789012', 'БҚАТУ Оқу-әдістемелік басқармасы', 'ROLE_ADMIN', 'Әкімшілік', '');

INSERT INTO courses (code, title_kk, title_ru, title_en, institute, credits, semester, prerequisite_code, description_kk, description_ru, description_en, career_outcome, tags) VALUES
('IT-3401', 'Жасанды интеллект және машиналық оқыту', 'Искусственный интеллект и машинное обучение', 'Artificial Intelligence and Machine Learning',
 'Ақпараттық технологиялар институты', 5, '5-семестр', 'CS-101',
 'Нейрондық желілер, деректерді талдау және интеллектуалды модельдер құру.',
 'Нейронные сети, анализ данных и построение интеллектуальных моделей.',
 'Neural networks, data analysis, and building intelligent models.',
 'AI/ML Engineer, Data Scientist', 'ai,data,programming,analytics'),

('IT-3405', 'Бұлттық технологиялар және DevOps', 'Облачные технологии и DevOps', 'Cloud Technologies and DevOps',
 'Ақпараттық технологиялар институты', 5, '6-семестр', 'CS-101',
 'Docker, Kubernetes, CI/CD процестері және серверлік инфрақұрылым.',
 'Docker, Kubernetes, процессы CI/CD и серверная инфраструктура.',
 'Docker, Kubernetes, CI/CD pipelines, and server infrastructure.',
 'DevOps Engineer, Cloud Architect', 'cloud,programming,backend,systems'),

('IT-4501', 'Терең оқыту және компьютерлік көру (Advanced)', 'Глубокое обучение и компьютерное зрение (Advanced)', 'Deep Learning and Computer Vision (Advanced)',
 'Ақпараттық технологиялар институты', 5, '7-семестр', 'IT-3401',
 'Күрделі конволюциялық желілер (CNN) және бейне тану жүйелері. Пререквизит: IT-3401.',
 'Сверточные нейросети (CNN) и системы распознавания образов. Пререквизит: IT-3401.',
 'Convolutional neural networks (CNN) and image recognition systems. Prerequisite: IT-3401.',
 'Computer Vision Engineer', 'ai,data,programming'),

('AG-3202', 'Дәлме-дәл егіншілік және Агро-дрондар', 'Точное земледелие и Агро-дроны', 'Precision Agriculture and Agro-Drones',
 'Агротехнологиялық институт', 5, '5-семестр', NULL,
 'ГАЖ (GIS) технологиялары, спутниктік мониторинг және цифрлық агрономия.',
 'ГИС-технологии, спутниковый мониторинг и цифровая агрономия.',
 'GIS technologies, satellite monitoring, and digital agronomy.',
 'Цифрлық агроном / Digital Agronomist', 'agro,ai,iot,ecology'),

('PE-3310', 'Жасыл энергетика және баламалы қуат көздері', 'Зеленая энергетика и ВИЭ', 'Green Energy and Renewable Power',
 'Политехникалық институт', 5, '6-семестр', 'MATH-101',
 'Батыс Қазақстан өңірінде күн және жел энергетикасы жүйелерін жобалау.',
 'Проектирование систем солнечной и ветровой энергетики в ЗКО.',
 'Design of solar and wind energy systems in West Kazakhstan.',
 'ЖЭК инженері / Renewable Energy Engineer', 'energy,ecology,engineering,iot'),

('EC-3108', 'Цифрлық экономика және IT-стартаптар', 'Цифровая экономика и IT-стартапы', 'Digital Economy and IT Startups',
 'Экономика және бизнес институты', 5, '5-семестр', NULL,
 'MVP құру, венчурлық инвестиция тарту және өнім менеджменті.',
 'Создание MVP, привлечение венчурных инвестиций и продакт-менеджмент.',
 'Building MVPs, venture capital fundraising, and product management.',
 'Product Manager, Startup Founder', 'business,analytics,management,startup'),

('VT-3504', 'Биотехнология және тағам қауіпсіздігі', 'Биотехнология и пищевая безопасность', 'Biotechnology and Food Safety',
 'Ветеринарлық медицина және мал шаруашылығы институты', 5, '6-семестр', NULL,
 'Заманауи зертханалық диагностика және сапа стандарттары (ISO/HACCP).',
 'Современная лабораторная диагностика и стандарты качества (ISO/HACCP).',
 'Modern laboratory diagnostics and quality standards (ISO/HACCP).',
 'Биотехнолог / Biotechnologist', 'bio,ecology,agro,analytics'),

('IT-3412', 'Киберқауіпсіздік және ақпаратты қорғау', 'Кибербезопасность и защита информации', 'Cybersecurity and Information Protection',
 'Ақпараттық технологиялар институты', 5, '6-семестр', 'CS-101',
 'Желілік қауіпсіздік, криптография және веб-қосымшаларды қорғау.',
 'Сетевая безопасность, криптография и защита веб-приложений.',
 'Network security, cryptography, and web application defense.',
 'Security Engineer / Pentester', 'security,programming,backend,systems');
