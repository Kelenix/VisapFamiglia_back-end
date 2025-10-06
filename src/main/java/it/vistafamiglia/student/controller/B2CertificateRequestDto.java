package it.vistafamiglia.student.controller;

public class B2CertificateRequestDto {
    private String filename;
    private String certificateType;
    private String score;

    // Getters et setters
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
    public String getCertificateType() { return certificateType; }
    public void setCertificateType(String certificateType) { this.certificateType = certificateType; }
    public String getScore() { return score; }
    public void setScore(String score) { this.score = score; }
}
