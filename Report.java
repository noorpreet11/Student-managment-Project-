import java.util.List;

// Polymorphism: every report type implements generate() its own way
public interface Report {
    void generate(List<Complaint> complaints);

    static void printList(List<Complaint> list) {
        if (list.isEmpty()) {
            System.out.println("  (no complaints)");
            return;
        }
        System.out.println(Complaint.header());
        list.forEach(System.out::println);
    }
}
