package it.vistafamiglia.vistafamilgia.student.dto;

public class WelcomeMessageDto {
    /** Texte principal du message d'accueil */
    private String welcomeText;

    /** Prénom de l'étudiant extrait de l'email */
    private String firstName;

    /** Type d'animation CSS à appliquer */
    private String animation;

    /** Message d'invitation pour les parents ou message spécial */
    private String parentInvitation;

    /** Langue du message d'accueil */
    private String language;

    /** Indique si l'étudiant est mineur */
    private boolean isMinor;

    // Getters et Setters
    public String getWelcomeText() { return welcomeText; }
    public void setWelcomeText(String welcomeText) { this.welcomeText = welcomeText; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getAnimation() { return animation; }
    public void setAnimation(String animation) { this.animation = animation; }

    public String getParentInvitation() { return parentInvitation; }
    public void setParentInvitation(String parentInvitation) { this.parentInvitation = parentInvitation; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public boolean isMinor() { return isMinor; }
    public void setMinor(boolean minor) { isMinor = minor; }

    /**
     * Builder pour créer des instances de WelcomeMessage.
     *
     * @return Une nouvelle instance du builder
     */
    public static WelcomeMessageBuilder builder() {
        return new WelcomeMessageBuilder();
    }

    /**
     * Builder pattern pour WelcomeMessage.
     *
     * <p>Permet la construction fluide d'instances WelcomeMessage
     * avec une API claire et lisible.</p>
     *
     * @author VisApp Team
     */
    public static class WelcomeMessageBuilder {
        private WelcomeMessageDto message = new WelcomeMessageDto();

        public WelcomeMessageBuilder welcomeText(String welcomeText) {
            message.welcomeText = welcomeText;
            return this;
        }

        public WelcomeMessageBuilder firstName(String firstName) {
            message.firstName = firstName;
            return this;
        }

        public WelcomeMessageBuilder animation(String animation) {
            message.animation = animation;
            return this;
        }

        public WelcomeMessageBuilder parentInvitation(String parentInvitation) {
            message.parentInvitation = parentInvitation;
            return this;
        }

        public WelcomeMessageBuilder language(String language) {
            message.language = language;
            return this;
        }

        public WelcomeMessageBuilder isMinor(boolean isMinor) {
            message.isMinor = isMinor;
            return this;
        }

        public WelcomeMessageDto build() {
            return message;
        }
    }
}
