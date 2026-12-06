package ma.enset.sdia;
import java.time.Instant;
import java.util.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/orders") public class OrderController {
  private final OrderRepository repository; private final InventoryClient inventory;
  OrderController(OrderRepository repository,InventoryClient inventory){this.repository=repository;this.inventory=inventory;}
  record ItemView(Long productId,int quantity,ProductView product){}
  record OrderView(Long id,String customer,Instant createdAt,List<ItemView> items){}
  private OrderView view(Order order){return new OrderView(order.id,order.customer,order.createdAt,order.items.stream().map(item->new ItemView(item.productId,item.quantity,inventory.get(item.productId))).toList());}
  @GetMapping public List<OrderView> list(){return repository.findAll().stream().map(this::view).toList();}
  @GetMapping("/{id}") public ResponseEntity<OrderView> one(@PathVariable Long id){return repository.findById(id).map(o->ResponseEntity.ok(view(o))).orElseGet(()->ResponseEntity.notFound().build());}
  @PostMapping public ResponseEntity<OrderView> add(@RequestBody CreateOrder input){
    if(input.customer()==null||input.customer().isBlank()||input.items()==null||input.items().isEmpty())return ResponseEntity.badRequest().build();
    Order order=new Order();order.customer=input.customer();order.createdAt=Instant.now();
    for(CreateItem source:input.items()){if(source.quantity()<1)return ResponseEntity.badRequest().build();inventory.get(source.productId());ProductItem item=new ProductItem();item.productId=source.productId();item.quantity=source.quantity();item.order=order;order.items.add(item);}
    return ResponseEntity.status(201).body(view(repository.save(order)));
  }
  record CreateItem(Long productId,int quantity){}
  record CreateOrder(String customer,List<CreateItem> items){}
  @Bean CommandLineRunner seedOrders(OrderRepository repository){return args->{Order order=new Order();order.customer="Client démo";order.createdAt=Instant.now();ProductItem item=new ProductItem();item.productId=1L;item.quantity=2;item.order=order;order.items.add(item);repository.save(order);};}
}
