package com.dispocol.dispofast.unit.orders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.dispocol.dispofast.modules.orders.application.impl.OrderEmailComposer;
import com.dispocol.dispofast.modules.orders.domain.BillingCompany;
import com.dispocol.dispofast.modules.orders.domain.SalesOrder;
import com.dispocol.dispofast.modules.quotes.domain.Prospect;
import com.dispocol.dispofast.modules.quotes.domain.Quotes;
import com.dispocol.dispofast.shared.MailService.application.interfaces.MailService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class OrderEmailComposerTest {

  private final MailService mailService = mock(MailService.class);
  private final OrderEmailComposer composer = new OrderEmailComposer(mailService);

  @Test
  void rdmMedicalOrderGoesOnlyToItsOwnAddress() {
    assertThat(recipientsFor(BillingCompany.RDM_MEDICAL)).containsExactly("carterardm@gmail.com");
  }

  @Test
  void orderWithoutCompanyIsTreatedAsDispocol() {
    assertThat(recipientsFor(null))
        .containsExactly(
            "informacion@dispocol.com", "mercadeo@dispocol.com", "raquintero@dispocol.com");
  }

  /** Orden convertida desde la cotización de un prospecto: no tiene cliente registrado. */
  private String[] recipientsFor(BillingCompany company) {
    Prospect prospect = new Prospect();
    prospect.setName("Prospecto Prueba");
    Quotes quote = new Quotes();
    quote.setProspect(prospect);
    SalesOrder order = new SalesOrder();
    order.setOrderNumber("ORD-TEST");
    order.setQuote(quote);
    order.setBillingCompany(company);

    composer.sendOrderCreatedEmail(order, List.of());

    ArgumentCaptor<String[]> to = ArgumentCaptor.forClass(String[].class);
    verify(mailService)
        .send(to.capture(), contains("Prospecto Prueba"), contains("Prospecto Prueba"));
    return to.getValue();
  }
}
