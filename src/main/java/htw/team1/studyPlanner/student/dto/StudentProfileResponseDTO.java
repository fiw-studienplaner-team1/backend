package htw.team1.studyPlanner.student.dto;

import htw.team1.studyPlanner.enums.StudyMode;

public record StudentProfileResponseDTO(String username,
                                        String emailAddress,
                                        String matriculationSemester,
                                        int semesterOfStudy,
                                        int standardPeriod,
                                        StudyMode studyMode) {
}
