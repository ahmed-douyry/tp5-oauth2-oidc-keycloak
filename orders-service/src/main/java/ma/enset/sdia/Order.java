package ma.enset.sdia;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
@Entity @Table(name="customer_orders") public class Order {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  public String customer;
  public Instant createdAt;
  @OneToMany(mappedBy="order",cascade=CascadeType.ALL,fetch=FetchType.EAGER) public List<ProductItem> items=new ArrayList<>();
}
