// Parent class shared by Resident and StaffMember (inheritance)
public class Person {
    protected String name;
    protected String contactNumber;

    public Person(String name, String contactNumber) {
        this.name = name;
        this.contactNumber = contactNumber;
    }

    public String getName() { return name; }
    public String getContactNumber() { return contactNumber; }
}
