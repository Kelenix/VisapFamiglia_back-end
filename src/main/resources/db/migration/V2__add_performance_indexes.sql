-- V2 : Ajout des index de performance
-- Ces index sont créés automatiquement par Hibernate en dev (ddl-auto: update).
-- Ce fichier s'applique uniquement en production (ddl-auto: validate + Flyway activé).

CREATE INDEX IF NOT EXISTS idx_dossiers_owner    ON visa_dossiers(user_id);
CREATE INDEX IF NOT EXISTS idx_dossiers_status   ON visa_dossiers(status);

CREATE INDEX IF NOT EXISTS idx_docassign_dossier  ON document_assignments(dossier_id);
CREATE INDEX IF NOT EXISTS idx_docassign_document ON document_assignments(document_id);

CREATE INDEX IF NOT EXISTS idx_messages_conversation ON messages(conversation_id);
CREATE INDEX IF NOT EXISTS idx_messages_created_at   ON messages(created_at);

CREATE INDEX IF NOT EXISTS idx_notifications_user    ON notifications(recipient_id);
CREATE INDEX IF NOT EXISTS idx_notifications_is_read ON notifications(is_read);

CREATE INDEX IF NOT EXISTS idx_onboarding_user ON student_onboarding(user_id);
