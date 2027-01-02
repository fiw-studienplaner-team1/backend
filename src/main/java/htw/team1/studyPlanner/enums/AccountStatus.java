package htw.team1.studyPlanner.enums;

// Status eines Kontos, wird aus den gespeicherten Zeitpunkten berechnet (siehe UserService)
public enum AccountStatus
{
    // Einladung verschickt, Passwort noch nicht festgelegt
    INVITED,
    // Selbst registriert, E-Mail-Adresse noch nicht bestaetigt
    UNVERIFIED,
    ACTIVE,
    ARCHIVED
}
