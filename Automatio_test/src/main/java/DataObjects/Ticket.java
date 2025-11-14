package DataObjects;

public class Ticket {

    private String id;
    private String date;
    private String depart;
    private String arrive;
    private String type;
    private String amount;

    public Ticket(String date, String depart, String arrive, String type, String amount) {
        this.date = date;
        this.depart = depart;
        this.arrive = arrive;
        this.type = type;
        this.amount = amount;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getDate() { return date; }
    public String getDepart() { return depart; }
    public String getArrive() { return arrive; }
    public String getType() { return type; }
    public String getAmount() { return amount; }

}