package ma.enset.sdia;
import jakarta.persistence.*;
@Entity public class Product {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  public String name; public double price; public int quantity;
  protected Product(){} public Product(String name,double price,int quantity){this.name=name;this.price=price;this.quantity=quantity;}
}
