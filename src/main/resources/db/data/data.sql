-- data.sql PostgreSQL - idempotent

INSERT INTO countries (code,name,region,active,display_order) VALUES
('CM','Cameroun','Afrique',true,1),
('IT','Italie','Europe',true,2),
('FR','France','Europe',true,3),
('US','Etats-Unis','Amerique du Nord',true,4),
('CA','Canada','Amerique du Nord',true,5),
('GB','Royaume-Uni','Europe',true,6),
('DE','Allemagne','Europe',true,7),
('ES','Espagne','Europe',true,8),
('BE','Belgique','Europe',true,9),
('CH','Suisse','Europe',true,10),
('SN','Senegal','Afrique',true,11),
('CI','Cote Ivoire','Afrique',true,12),
('MA','Maroc','Afrique',true,13),
('TN','Tunisie','Afrique',true,14),
('DZ','Algerie','Afrique',true,15),
('NG','Nigeria','Afrique',true,16),
('GH','Ghana','Afrique',true,17),
('KE','Kenya','Afrique',true,18),
('ZA','Afrique du Sud','Afrique',true,19),
('EG','Egypte','Afrique',true,20),
('PT','Portugal','Europe',true,21),
('NL','Pays-Bas','Europe',true,22),
('AT','Autriche','Europe',true,23),
('BR','Bresil','Amerique du Sud',true,24),
('CN','Chine','Asie',true,25)
ON CONFLICT (code) DO NOTHING;

INSERT INTO language_certificate_types (code,name,language,description,available_levels,active,display_order) VALUES
('DELF_A1','DELF A1','Francais','Diplome Etudes Langue Francaise A1','A1',true,1),
('DELF_A2','DELF A2','Francais','Diplome Etudes Langue Francaise A2','A2',true,2),
('DELF_B1','DELF B1','Francais','Diplome Etudes Langue Francaise B1','B1',true,3),
('DELF_B2','DELF B2','Francais','Diplome Etudes Langue Francaise B2','B2',true,4),
('DALF_C1','DALF C1','Francais','Diplome Approfondi Langue Francaise C1','C1',true,5),
('TCF','TCF','Francais','Test Connaissance Francais','A1,A2,B1,B2,C1,C2',true,7),
('TEF','TEF','Francais','Test Evaluation Francais','A1,A2,B1,B2,C1,C2',true,8),
('TOEFL','TOEFL','Anglais','Test of English as a Foreign Language','Beginner,Advanced',true,9),
('IELTS','IELTS','Anglais','International English Language Testing System','A1,A2,B1,B2',true,10),
('TOEIC','TOEIC','Anglais','Test of English for International Communication','Beginner',true,11),
('CAMBRIDGE_FCE','Cambridge FCE','Anglais','First Certificate in English','B2',true,12),
('CAMBRIDGE_CAE','Cambridge CAE','Anglais','Certificate in Advanced English','C1',true,13),
('CAMBRIDGE_CPE','Cambridge CPE','Anglais','Certificate of Proficiency in English','C2',true,14),
('CELI_B1','CELI B1','Italien','Certificazione Lingua Italiana B1','B1',true,17),
('CELI_B2','CELI B2','Italien','Certificazione Lingua Italiana B2','B2',true,18),
('CILS_B2','CILS B2','Italien','Certificazione Italiano Straniero B2','B2',true,24),
('PLIDA_B2','PLIDA B2','Italien','Progetto Lingua Italiana Dante Alighieri B2','B2',true,30)
ON CONFLICT (code) DO NOTHING;

INSERT INTO education_levels (code,name,description,level_order,active,display_order) VALUES
('BAC','Baccalaureat','Diplome fin etudes secondaires',1,true,1),
('BAC_PLUS_1','Bac +1','Premiere annee superieure',2,true,2),
('BAC_PLUS_2','Bac +2','Deuxieme annee superieure',3,true,3),
('LICENCE','Licence','Diplome premier cycle 3 ans',4,true,4),
('MAITRISE','Maitrise','Diplome deuxieme cycle 4 ans',5,true,5),
('MASTER','Master','Diplome deuxieme cycle 5 ans',6,true,6),
('MASTER_2','Master 2','Diplome deuxieme cycle approfondi',7,true,7),
('DOCTORAT','Doctorat','Diplome troisieme cycle',8,true,8),
('BTS','BTS','Brevet de Technicien Superieur',3,true,9),
('DUT','DUT','Diplome Universitaire de Technologie',3,true,10),
('CAP','CAP','Certificat Aptitude Professionnelle',1,true,12)
ON CONFLICT (code) DO NOTHING;

INSERT INTO relationship_types (code,name,description,category,active,display_order) VALUES
('PARENT','Parent','Pere ou mere','FAMILLE',true,1),
('TUTEUR','Tuteur legal','Tuteur legal','FAMILLE',true,2),
('ONCLE','Oncle/Tante','Oncle ou tante','FAMILLE',true,3),
('COUSIN','Cousin/Cousine','Cousin ou cousine','FAMILLE',true,4),
('GRAND_PARENT','Grand-parent','Grand-pere ou grand-mere','FAMILLE',true,5),
('FRERE','Frere/Soeur','Frere ou soeur','FAMILLE',true,6),
('GARANT_FINANCIER','Garant financier','Garant financier','GARANT',true,7),
('GARANT_MORAL','Garant moral','Garant moral','GARANT',true,8),
('SPONSOR','Sponsor','Sponsor','GARANT',true,9),
('AMI','Ami famille','Ami proche famille','AUTRE',true,10),
('CONSEILLER','Conseiller','Conseiller academique','AUTRE',true,11),
('AUTRE','Autre','Autre type relation','AUTRE',true,12)
ON CONFLICT (code) DO NOTHING;

INSERT INTO institution_types (code,name,description,active,display_order,created_at,updated_at) VALUES
('UNIVERSITE','Universite','Etablissement enseignement superieur',true,1,now(),now()),
('ECOLE_LANGUE','Ecole de langue','Ecole specialisee langues',true,2,now(),now()),
('AGENCE_VOYAGE','Agence de voyage','Agence de voyages',true,3,now(),now()),
('ASSURANCE','Assurance','Compagnie assurance',true,4,now(),now()),
('BANQUE','Banque','Etablissement bancaire',true,5,now(),now()),
('CONSULAT','Consulat','Representation diplomatique',true,6,now(),now()),
('ORGANISME_FORMATION','Organisme formation','Organisme formations',true,7,now(),now()),
('ASSOCIATION','Association','Association but non lucratif',true,8,now(),now()),
('FONDATION','Fondation','Fondation caritative',true,9,now(),now()),
('AUTRE','Autre','Autre institution',true,10,now(),now())
ON CONFLICT (code) DO NOTHING;

INSERT INTO department_types (code,name,description,active,display_order) VALUES
('VALIDATION','Validation documents','Service validation',true,1),
('SUPPORT','Support client','Service assistance',true,2),
('ADMIN','Administration','Service administratif',true,3),
('FINANCE','Finance','Service financier',true,4),
('RH','Ressources Humaines','Service RH',true,5),
('TECHNIQUE','Technique','Service technique',true,6),
('COMMERCIAL','Commercial','Service commercial',true,7),
('JURIDIQUE','Juridique','Service juridique',true,8),
('PARTENARIAT','Partenariat','Service partenaires',true,9),
('QUALITE','Qualite','Service controle qualite',true,10)
ON CONFLICT (code) DO NOTHING;

INSERT INTO users (id,email,password_hash,first_name,last_name,account_activated,email_verified,premium_active,messaging_activated,preferred_locale,created_at,updated_at)
VALUES (gen_random_uuid(),'admin@visapp.test','$2a$10$1v5O0Q0iKIlxFuRlVYg00OQANDrr8scTiXPMtLoVmMXBk2h/viH8q','Super','Admin',true,true,false,false,'fr',now(),now())
ON CONFLICT (email) DO NOTHING;

INSERT INTO user_roles (user_id,role_name)
SELECT id,'ROLE_ADMIN' FROM users WHERE email='admin@visapp.test'
AND NOT EXISTS (SELECT 1 FROM user_roles WHERE user_id=(SELECT id FROM users WHERE email='admin@visapp.test') AND role_name='ROLE_ADMIN');

-- Configuration du hero (éditable depuis l'admin)
INSERT INTO site_configs (config_key, config_value, description) VALUES
('hero.title',        'Votre avenir en Italie commence ici',                                                                                                                    'Titre principal de la section hero'),
('hero.description',  'Simplifiez votre processus d''immigration étudiant avec VisApp Famiglia. Nous vous guidons à chaque étape, de la recherche d''université jusqu''à l''obtention de votre visa.', 'Description de la section hero'),
('hero.badge.text',   'VISAPP FAMIGLIA',                                                                                                                               'Texte du badge principal (néon)'),
('hero.tagline',      'POWERED BY YONK''S LABS™',                                                                                                                       'Sous-titre sous le badge'),
('hero.logo.url',     '/favicon.ico',                                                                                                                                    'URL du logo (chemin ou URL complète)'),
('hero.btn1.text',    'Commencer',                                                                                                                                               'Texte du bouton principal'),
('hero.btn2.text',    'En savoir plus',                                                                                                                                          'Texte du bouton secondaire'),
('hero.whatsapp.url', 'https://whatsapp.com',                                                                                                                                    'Lien du canal WhatsApp'),
('hero.whatsapp.text','Rejoindre le canal WhatsApp',                                                                                                                             'Texte du bouton WhatsApp')
ON CONFLICT (config_key) DO NOTHING;

-- Bandeau ticker / ACTU FLASH
INSERT INTO site_configs (config_key, config_value, description) VALUES
('ticker.visible',     'true',                                'Afficher ou masquer le bandeau ticker'),
('ticker.badge.text',  'ACTU FLASH',                          'Texte du badge orange du ticker'),
('ticker.badge.color', '#f59e0b',                             'Couleur du badge (format hex)'),
('ticker.item.1.text', 'Circolate 2026 IT 🚀 L''essentiel à Savoir !', 'Message ticker 1'),
('ticker.item.1.url',  '/blog',                                          'Lien du message ticker 1'),
('ticker.item.2.text', 'Nouveau : VisApp TOLCs disponible maintenant',   'Message ticker 2'),
('ticker.item.2.url',  '/tolcs',                                         'Lien ticker 2'),
('ticker.item.3.text', 'LE GARANT : accompagnement financier pour votre visa étudiant', 'Message ticker 3'),
('ticker.item.3.url',  '/visa-premium',                                  'Lien ticker 3')
ON CONFLICT (config_key) DO NOTHING;

-- Lien WhatsApp flottant
INSERT INTO site_configs (config_key, config_value, description) VALUES
('social.whatsapp.url', 'https://whatsapp.com', 'Lien du bouton WhatsApp flottant')
ON CONFLICT (config_key) DO NOTHING;

-- Items de navigation (8 items)
INSERT INTO site_configs (config_key, config_value, description) VALUES
('navbar.item.1.text', 'Accueil',          'Texte nav 1'),
('navbar.item.1.url',  '/',                'URL nav 1'),
('navbar.item.2.text', 'Services',         'Texte nav 2'),
('navbar.item.2.url',  '/services',        'URL nav 2'),
('navbar.item.3.text', 'Blog & Actualités','Texte nav 3'),
('navbar.item.3.url',  '/blog',            'URL nav 3'),
('navbar.item.4.text', 'Médiathèque',      'Texte nav 4'),
('navbar.item.4.url',  '/mediatheque',     'URL nav 4'),
('navbar.item.5.text', 'Codice Fiscale',   'Texte nav 5'),
('navbar.item.5.url',  '/codice-fiscale',  'URL nav 5'),
('navbar.item.6.text', 'Zio Fabrizio',     'Texte nav 6'),
('navbar.item.6.url',  '/zio-fabrizio',    'URL nav 6'),
('navbar.item.7.text', 'VisApp TOLCs',     'Texte nav 7'),
('navbar.item.7.url',  '/tolcs',           'URL nav 7'),
('navbar.item.8.text', 'Visa Premium',     'Texte nav 8'),
('navbar.item.8.url',  '/visa-premium',    'URL nav 8')
ON CONFLICT (config_key) DO NOTHING;

-- ──────────────────────────────────────────────────────────────
-- Mise à jour du CHECK constraint sur documents.status
-- Hibernate ddl-auto:update ne met pas à jour les CHECK constraints
-- existants lorsque l'enum Java évolue. On drop/recreate de manière
-- idempotente pour inclure toutes les valeurs de DocVerificationStatus.
-- ──────────────────────────────────────────────────────────────
ALTER TABLE documents DROP CONSTRAINT IF EXISTS documents_status_check;
ALTER TABLE documents ADD CONSTRAINT documents_status_check
    CHECK (status IN ('UPLOADED','IN_REVIEW','VERIFIED','REJECTED','ARCHIVED'));

-- Soft delete columns handled by Hibernate ddl-auto:update
