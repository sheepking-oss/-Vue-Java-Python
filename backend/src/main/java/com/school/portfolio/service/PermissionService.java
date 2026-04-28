package com.school.portfolio.service;

import com.school.portfolio.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Slf4j
@Service
public class PermissionService {

    public static class Role {
        public static final int ADMIN = 1;
        public static final int TEACHER = 2;
        public static final int STUDENT = 3;
        public static final int PARENT = 4;
        public static final int AUDITOR = 5;
    }

    public static class Visibility {
        public static final int PRIVATE = 0;
        public static final int TEACHER_ONLY = 1;
        public static final int STUDENT_VISIBLE = 2;
        public static final int PARENT_VISIBLE = 3;
        public static final int PUBLIC = 4;
    }

    private static final Set<Integer> ADMIN_ROLES = new HashSet<>(Arrays.asList(Role.ADMIN));
    private static final Set<Integer> TEACHER_ROLES = new HashSet<>(Arrays.asList(Role.ADMIN, Role.TEACHER, Role.AUDITOR));
    private static final Set<Integer> STUDENT_ROLES = new HashSet<>(Arrays.asList(Role.ADMIN, Role.TEACHER, Role.STUDENT));
    private static final Set<Integer> PARENT_ROLES = new HashSet<>(Arrays.asList(Role.ADMIN, Role.TEACHER, Role.PARENT));
    private static final Set<Integer> AUDITOR_ROLES = new HashSet<>(Arrays.asList(Role.ADMIN, Role.AUDITOR));

    public boolean isAdmin(Integer role) {
        return role != null && role == Role.ADMIN;
    }

    public boolean isTeacher(Integer role) {
        return role != null && role == Role.TEACHER;
    }

    public boolean isStudent(Integer role) {
        return role != null && role == Role.STUDENT;
    }

    public boolean isParent(Integer role) {
        return role != null && role == Role.PARENT;
    }

    public boolean isAuditor(Integer role) {
        return role != null && role == Role.AUDITOR;
    }

    public boolean canManageUsers(Integer role) {
        return isAdmin(role);
    }

    public boolean canManageDimensions(Integer role) {
        return isAdmin(role);
    }

    public boolean canCreatePortfolio(Integer role) {
        return isTeacher(role) || isStudent(role) || isAdmin(role);
    }

    public boolean canEditPortfolio(Integer role, Long portfolioOwnerId, Long currentUserId) {
        if (isAdmin(role)) {
            return true;
        }
        if (isTeacher(role)) {
            return true;
        }
        if (isStudent(role)) {
            return currentUserId != null && currentUserId.equals(portfolioOwnerId);
        }
        return false;
    }

    public boolean canViewPortfolio(Integer role) {
        return true;
    }

    public boolean canSubmitReview(Integer role) {
        return isAuditor(role) || isTeacher(role) || isAdmin(role);
    }

    public boolean canWriteComment(Integer role) {
        return isTeacher(role) || isAdmin(role);
    }

    public boolean canWriteFeedback(Integer role) {
        return isParent(role) || isStudent(role) || isAdmin(role);
    }

    public boolean canReplyFeedback(Integer role) {
        return isTeacher(role) || isAdmin(role);
    }

    public boolean canCreateArchive(Integer role) {
        return isAdmin(role) || isTeacher(role);
    }

    public boolean canLockArchive(Integer role) {
        return isAdmin(role);
    }

    public boolean canViewStudentProfile(Integer viewerRole, Long targetStudentId, 
                                          Long viewerStudentId, Long viewerParentId,
                                          Long targetParentId) {
        if (isAdmin(viewerRole) || isTeacher(viewerRole)) {
            return true;
        }
        if (isStudent(viewerRole)) {
            return viewerStudentId != null && viewerStudentId.equals(targetStudentId);
        }
        if (isParent(viewerRole)) {
            return viewerParentId != null && viewerParentId.equals(targetParentId);
        }
        return false;
    }

    public Integer getPortfolioVisibility(Integer portfolioStatus, Integer userRole) {
        if (isAdmin(userRole) || isTeacher(userRole)) {
            return Visibility.PUBLIC;
        }
        
        switch (portfolioStatus) {
            case 0:
                return Visibility.PRIVATE;
            case 1:
            case 2:
                return Visibility.TEACHER_ONLY;
            case 3:
            case 4:
            case 5:
                return Visibility.PUBLIC;
            default:
                return Visibility.PRIVATE;
        }
    }

    public boolean canViewMaterialStatus(Integer materialStatus, Integer userRole) {
        if (isAdmin(userRole) || isTeacher(userRole)) {
            return true;
        }
        return materialStatus != null;
    }

    public String getRoleName(Integer role) {
        if (role == null) {
            return "未知";
        }
        switch (role) {
            case Role.ADMIN:
                return "管理员";
            case Role.TEACHER:
                return "教师";
            case Role.STUDENT:
                return "学生";
            case Role.PARENT:
                return "家长";
            case Role.AUDITOR:
                return "审核员";
            default:
                return "未知";
        }
    }

    public Set<Integer> getVisibleStatusesForRole(Integer role) {
        Set<Integer> statuses = new HashSet<>();
        
        if (isAdmin(role) || isTeacher(role) || isAuditor(role)) {
            statuses.addAll(Arrays.asList(0, 1, 2, 3, 4, 5));
        } else if (isStudent(role)) {
            statuses.addAll(Arrays.asList(0, 3, 4, 5));
        } else if (isParent(role)) {
            statuses.addAll(Arrays.asList(3, 5));
        }
        
        return statuses;
    }

    public boolean canModifyArchivedData(Integer role) {
        return false;
    }

    public boolean isArchivedStatus(Integer status) {
        return status != null && status == 5;
    }
}
