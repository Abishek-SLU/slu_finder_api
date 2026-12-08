
package com.app.service;

import java.util.List;
import java.util.UUID;

import com.app.dto.DeleteAccountDTO;
import com.app.dto.StudentBlockDTO;
import com.app.dto.StudentReportDTO;

public interface IStudentSafetyService {

    void blockStudent(
            String username, UUID blockedUserId);

    void unblockStudent(
            String username, UUID blockedUserId);

    List<StudentBlockDTO> getBlockedStudents(
            String username);

    UUID reportStudent(
            String username, StudentReportDTO request);

    void deleteAccount(
            String username, DeleteAccountDTO request);
}
