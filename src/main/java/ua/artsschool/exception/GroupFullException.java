package ua.artsschool.exception;

public class GroupFullException extends ArtsSchoolException {
    public GroupFullException(String groupName) {
        super("Група '" + groupName + "' вже заповнена до максимальної кількості учнів");
    }
}
