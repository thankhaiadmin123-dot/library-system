package vn.edu.ictu.library.controller;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.edu.ictu.library.dto.Dtos.*;
import vn.edu.ictu.library.entity.LoanStatus;
import vn.edu.ictu.library.service.LoanService;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {
    private final LoanService loans;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanDto borrow(Principal p, @Valid @RequestBody LoanRequest r) {
        return loans.borrow(p.getName(), r.bookId());
    }

    @PostMapping("/{id}/return")
    public LoanDto giveBack(Principal p, @PathVariable Long id) {
        return loans.giveBack(p.getName(), id);
    }

    @GetMapping("/my")
    public List<LoanDto> mine(Principal p) {
        return loans.myLoans(p.getName());
    }

    @GetMapping("/{id}")
    public LoanDto get(Principal p, @PathVariable Long id) {
        return loans.get(p.getName(), id);
    }

    @GetMapping
    public List<LoanDto> all(@RequestParam(required = false) LoanStatus status) {
        return loans.all(status);
    }
}
