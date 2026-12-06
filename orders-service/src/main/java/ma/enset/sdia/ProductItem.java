package ma.enset.sdia;
import jakarta.persistence.*;
@Entity public class ProductItem {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  public Long productId;
  public int quantity;
  @ManyToOne @com.fasterxml.jackson.annotation.JsonIgnore public Order order;
  protected ProductItem() {}
}
