package htw.team1.studyPlanner.enums;

public enum PrerequisiteMode
{
	NOTWENDIG,
	EMPFOHLEN,
	NOTWENDIG_ABER_IM_SELBEN_SEMESTER_ERLAUBT;

	// Darf die Voraussetzung auch im selben Semester liegen (statt nur davor)?
	public boolean isSameSemesterAllowed()
	{
		return this == NOTWENDIG_ABER_IM_SELBEN_SEMESTER_ERLAUBT;
	}
}
