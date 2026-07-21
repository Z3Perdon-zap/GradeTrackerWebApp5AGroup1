package ph.edu.dlsu.lbycpob.gradetrackerwebapp.util;

public final class IDVerifier {

    private IDVerifier() { }
    public static boolean isValidID(String idNumber) {
        if (idNumber == null || idNumber.length() != GradeConstants.ID_LENGTH)
            return false;
        if (!idNumber.chars().allMatch(Character::isDigit))
            return false;
        return calculateDotProduct(idNumber) % GradeConstants.ID_DIVISOR == 0;
    }
    public static String getIDRole(String idNumber) {
        int quotient = calculateDotProduct(idNumber) / GradeConstants.ID_DIVISOR;
        return (quotient >= GradeConstants.FACULTY_THRESHOLD) ? "faculty" : "student";
    }
    public static String validateID(String idNumber) {
        if (idNumber == null || idNumber.length() != GradeConstants.ID_LENGTH)
            return "Invalid ID number. Please enter "
                    + GradeConstants.ID_LENGTH + " digits.";

        if (!idNumber.chars().allMatch(Character::isDigit))
            return "Invalid ID number. All characters must be digits.";

        if (!isValidID(idNumber))
            return "Invalid ID number. Dot product must be divisible by "
                    + GradeConstants.ID_DIVISOR + ".";

        return "Valid " + getIDRole(idNumber) + " ID number.";
    }
    private static int calculateDotProduct(String idNumber) {
        final int[] WEIGHTS = {8, 7, 6, 5, 4, 3, 2, 1};
        int sum = 0;
        for (int i = 0; i < idNumber.length(); i++) {
            sum += Character.getNumericValue(idNumber.charAt(i)) * WEIGHTS[i];
        }
        return sum;
    }
}
