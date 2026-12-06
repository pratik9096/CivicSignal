package com.civicsignal.controller;
import com.civicsignal.dto.*; import com.civicsignal.model.*; import com.civicsignal.service.IssueService;
import jakarta.validation.Valid; import org.springframework.http.HttpStatus; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/issues")
public class IssueController {
 private final IssueService service; public IssueController(IssueService service){this.service=service;}
 @GetMapping public List<Issue> all(@RequestParam(required=false) IssueStatus status){return status==null?service.all():service.byStatus(status);}
 @GetMapping("/{id}") public Issue get(@PathVariable Long id){return service.get(id);}
 @GetMapping("/{id}/pmc-access") public java.util.Map<String,Boolean> pmcAccess(@PathVariable Long id,Authentication auth){boolean admin=auth!=null&&auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_ADMIN"));return java.util.Map.of("allowed",auth!=null&&service.canSendToPmc(id,auth.getName(),admin));}
 @GetMapping("/mine") public List<Issue> mine(Authentication auth){return service.mine(auth.getName());}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Issue create(@Valid @RequestBody IssueRequest request,Authentication auth){boolean guest=auth==null||auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken;return service.create(request,guest?null:auth.getName());}
 @PostMapping("/{id}/send-to-pmc") public Issue sendToPmc(@PathVariable Long id,Authentication auth){boolean admin=auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_ADMIN"));return service.sendToPmc(id,auth.getName(),admin);}
 @PutMapping("/{id}") public Issue update(@PathVariable Long id,@Valid @RequestBody IssueUpdateRequest request){return service.update(id,request);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.delete(id);}
}
