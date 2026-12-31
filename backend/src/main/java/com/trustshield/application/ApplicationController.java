package com.trustshield.application;
import jakarta.validation.Valid; import org.springframework.data.domain.*; import org.springframework.data.web.PageableDefault; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api") public class ApplicationController {
 private final ApplicationService service; public ApplicationController(ApplicationService service){this.service=service;}
 @PostMapping("/applications") public CustomerApplication create(@Valid @RequestBody OnboardingRequest request){return service.submit(request,"demo-operator");}
 @GetMapping("/applications") public Page<CustomerApplication> list(@RequestParam(required=false) String q,@RequestParam(defaultValue="false") boolean flagged,@PageableDefault(size=20,sort="createdAt",direction=Sort.Direction.DESC) Pageable pageable){return service.list(q,flagged,pageable);}
 @GetMapping("/applications/{id}") public CustomerApplication get(@PathVariable UUID id){return service.get(id);}
 @PostMapping("/applications/{id}/verify") public CustomerApplication verify(@PathVariable UUID id){return service.get(id);}
 @GetMapping("/applications/{id}/audit") public List<AuditRecord> audit(@PathVariable UUID id){service.get(id);return service.audit(id);}
 @GetMapping("/dashboard/metrics") public Map<String,Object> metrics(){return service.metrics();}
 @GetMapping("/health") public Map<String,String> health(){return Map.of("status","UP","disclaimer","Synthetic-data demonstration; identity checks are simulated.");}
}
