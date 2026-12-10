package com.dispocol.dispofast.modules.inventory.api.controllers;

import com.dispocol.dispofast.modules.iam.application.interfaces.UserService;
import org.springframework.security.core.Authentication;
import com.dispocol.dispofast.modules.inventory.api.dtos.InventoryFilterDTO;
import com.dispocol.dispofast.modules.inventory.api.dtos.InventoryResponseDTO;
import com.dispocol.dispofast.modules.inventory.application.interfaces.InventoryService;
import com.dispocol.dispofast.modules.inventory.domain.StockState;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

  private final InventoryService inventoryService;
  private final UserService userService;

  @GetMapping
  @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
  public ResponseEntity<Page<InventoryResponseDTO>> getAllInventory(
      Pageable pageable,
      @RequestParam(required = false) String search,
      @RequestParam(required = false) StockState state,
      Authentication authentication) {

    InventoryFilterDTO filter = new InventoryFilterDTO();
    filter.setSearch(search);
    filter.setState(state);

    boolean isAdmin =
        authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

    if (isAdmin) {
      return ResponseEntity.ok(
          inventoryService.getInventoryStockForAllProducts(pageable, filter));
    }

    UUID userId = userService.getUserByEmail(authentication.getName()).getId();

    return ResponseEntity.ok(
        inventoryService.getInventoryStockForUser(pageable, filter, userId));
  }

  @GetMapping("/product/{productId}")
  @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
  public ResponseEntity<InventoryResponseDTO> getStockByProduct(@PathVariable UUID productId) {
    return ResponseEntity.ok(inventoryService.getStockByProductId(productId));
  }

  @PutMapping("/product/{productId}/adjust")
  @PreAuthorize("hasAuthority('INVENTORY_EDIT')")
  public ResponseEntity<InventoryResponseDTO> adjustStock(
      @PathVariable UUID productId, @RequestBody int delta) {
    return ResponseEntity.ok(inventoryService.adjustStock(productId, delta));
  }
}
