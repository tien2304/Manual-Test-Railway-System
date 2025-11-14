package DataObjects.enumData;

public enum TicketAmount {

    ONE("1");

    private final String value;

    TicketAmount(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}