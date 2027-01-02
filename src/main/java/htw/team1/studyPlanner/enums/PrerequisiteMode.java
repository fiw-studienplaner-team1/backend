package htw.team1.studyPlanner.enums;

public enum PrerequisiteMode
{
	NOTWENDIG,
	EMPFOHLEN,
	NOTWENDIG_ABER_IM_SELBEN_SEMESTER_ERLAUBT,
	// Untergrenze, die nur mit Antrag beim Pruefungsausschuss reicht (Bachelorarbeit).
	// Die regulaere, hoehere Grenze steht daneben als EMPFOHLEN.
	NOTWENDIG_AUF_ANTRAG;

	// Notwendig (in irgendeiner Form) oder nur empfohlen?
	public boolean isRequired()
	{
		return this != EMPFOHLEN;
	}

	// Darf die Voraussetzung auch im selben Semester liegen (statt nur davor)?
	public boolean isSameSemesterAllowed()
	{
		return this == NOTWENDIG_ABER_IM_SELBEN_SEMESTER_ERLAUBT;
	}
}
