package com.dispocol.dispofast.modules.quotes.api.dtos;

import com.dispocol.dispofast.modules.orders.domain.BillingCompany;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateQuoteRequestDTO {

  private UUID accountId;

  private ProspectDTO prospect;

  /** Empresa que factura. Si llega vacía, la cotización se trata como de DISPOCOL. */
  private BillingCompany billingCompany;
}
