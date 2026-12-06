package ma.enset.sdia;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="inventory",url="${inventory.url}") public interface InventoryClient {
  @GetMapping("/api/products/{id}") ProductView get(@PathVariable Long id);
}
record ProductView(Long id,String name,double price,int quantity) {}
