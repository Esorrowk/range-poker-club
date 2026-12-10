package club.range.model;

/** Клуб сети RANGE (собственный или франчайзинговый). */
public class Club {
    private int id;
    private String city;
    private String address;
    private String phone;
    private String hours;
    private boolean main;
    private boolean franchise;

    public String getPhoneHref() { return phone == null ? "" : phone.replaceAll("[^+0-9]", ""); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getHours() { return hours; }
    public void setHours(String hours) { this.hours = hours; }
    public boolean isMain() { return main; }
    public void setMain(boolean main) { this.main = main; }
    public boolean isFranchise() { return franchise; }
    public void setFranchise(boolean franchise) { this.franchise = franchise; }
}
