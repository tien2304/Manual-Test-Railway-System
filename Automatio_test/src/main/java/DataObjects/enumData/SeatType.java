package DataObjects.enumData;

public enum SeatType {

    SOFT_BED_AC("Soft bed with air conditioner");

    private final String value;

    SeatType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}