package com.dispocol.dispofast.modules.quotes.domain;

import com.dispocol.dispofast.modules.customers.domain.Client;
import com.dispocol.dispofast.modules.customers.domain.RetefuenteType;
import com.dispocol.dispofast.modules.iam.domain.AppUser;
import com.dispocol.dispofast.modules.orders.domain.BillingCompany;
import com.dispocol.dispofast.modules.pricelist.domain.PriceList;
import com.dispocol.dispofast.shared.location.domain.City;
import com.dispocol.dispofast.shared.location.domain.LocationZone;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "quotes")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Quotes {
  @Id @GeneratedValue private UUID id;

  @Column(nullable = false, unique = true, length = 255)
  private String number;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false)
  private QuoteStatus status;

  @Enumerated(EnumType.STRING)
  @Column(name = "payment_condition")
  private PaymentCondition paymentCondition;

  @Enumerated(EnumType.STRING)
  @Column(name = "offer_validity")
  private OfferValidity offerValidity;

  // ── Relaciones ───────────────────────────────────────────────

  @ManyToOne
  @JoinColumn(name = "account_id", nullable = true)
  private Client account;

  @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "prospect_id", nullable = true)
  private Prospect prospect;

  @ManyToOne
  @JoinColumn(name = "seller_id", nullable = false)
  private AppUser seller;

  @ManyToOne
  @JoinColumn(name = "city_id", nullable = true)
  private City city;

  @Enumerated(EnumType.STRING)
  @Column(name = "location_zone")
  private LocationZone zone;

  @ManyToOne
  @JoinColumn(name = "price_list_id", nullable = false)
  private PriceList priceList;

  @Column(name = "shipment_address", columnDefinition = "text")
  private String shipmentAddress;

  /** Marca manual: la cotización incluye producto sin stock disponible actualmente. */
  @Column(name = "backorder", nullable = false)
  private boolean backorder = false;

  /** Empresa que factura. Si está vacía, la cotización se trata como de DISPOCOL. */
  @Enumerated(EnumType.STRING)
  @Column(name = "billing_company", length = 30)
  private BillingCompany billingCompany;

  @OneToMany(
      mappedBy = "quote",
      cascade = CascadeType.ALL,
      orphanRemoval = true,
      fetch = FetchType.LAZY)
  private List<QuoteItem> items = new ArrayList<>();

  // ── Campos financieros ───────────────────────────────────────

  /** Suma bruta de (cantidad × precio unitario) sin impuestos ni descuentos. */
  @Column(name = "subtotal_amount", nullable = false, precision = 18, scale = 2)
  private BigDecimal subtotalAmount = BigDecimal.ZERO;

  /** Tasa del descuento comercial (ej. 0.15 = 15%). Editable por cotización. */
  @Column(name = "commercial_discount_rate", nullable = false, precision = 7, scale = 4)
  private BigDecimal commercialDiscountRate = BigDecimal.ZERO;

  /** Monto calculado del descuento comercial = subtotal × commercialDiscountRate. */
  @Column(name = "commercial_discount_amount", nullable = false, precision = 18, scale = 2)
  private BigDecimal commercialDiscountAmount = BigDecimal.ZERO;

  /** Tasa de otros descuentos adicionales (ej. 0.05 = 5%). */
  @Column(name = "other_discounts_rate", nullable = false, precision = 7, scale = 4)
  private BigDecimal otherDiscountsRate = BigDecimal.ZERO;

  /** Monto calculado de otros descuentos = subtotal × otherDiscountsRate. */
  @Column(name = "other_discounts_amount", nullable = false, precision = 18, scale = 2)
  private BigDecimal otherDiscountsAmount = BigDecimal.ZERO;

  /** Tasa del IVA aplicada (ej. 0.19 = 19%). */
  @Column(name = "iva_rate", nullable = false, precision = 7, scale = 4)
  private BigDecimal ivaRate = new BigDecimal("0.19");

  /** Suma de los montos de IVA de todos los ítems. */
  @Column(name = "iva_amount", nullable = false, precision = 18, scale = 2)
  private BigDecimal ivaAmount = BigDecimal.ZERO;

  /** Tasa de retefuente (null para personas naturales). */
  @Column(name = "retefuente_rate", precision = 7, scale = 4)
  private BigDecimal retefuenteRate;

  /** Monto de retefuente (null para personas naturales). */
  @Column(name = "retefuente_amount", precision = 18, scale = 2)
  private BigDecimal retefuenteAmount;

  /**
   * Anulación opcional del tipo de retefuente a nivel de cotización; null = usar el del cliente.
   */
  @Enumerated(EnumType.STRING)
  @Column(name = "retefuente_type_override")
  private RetefuenteType retefuenteTypeOverride;

  /**
   * Total a pagar = subtotal - descuento comercial - otros descuentos + IVA - retefuente + flete.
   */
  @Column(name = "total_amount", nullable = false, precision = 18, scale = 2)
  private BigDecimal totalAmount = BigDecimal.ZERO;

  /** Flete, sumado directamente al total. */
  @Column(name = "freight", nullable = false, precision = 18, scale = 2)
  private BigDecimal freight = BigDecimal.ZERO;

  // ── Auditoría ────────────────────────────────────────────────

  @CreationTimestamp
  @Column(name = "created_at", nullable = false)
  private OffsetDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private OffsetDateTime updatedAt;
}
