# Spain Veri\*Factu — Deep Dive

**Rule ID:** `VERIFACTU`
**Official Name:** Sistema de Verificación de Facturas (SIF)
**Legal Basis:** Royal Decree RD 1007/2023 + Ministerial Order HAC/1177/2024
**Enforcement Authority:** Agencia Estatal de Administración Tributaria (AEAT)

---

## What Is Veri\*Factu?

Veri*Factu is Spain's mandatory electronic invoicing verification system introduced by Royal Decree 1007/2023, developing Law 11/2021 against tax fraud. It requires all software that generates invoices to:

1. Cryptographically chain each invoice to the previous one (tamper-evident ledger)
2. Generate a QR code pointing to the AEAT verification portal for each invoice
3. Optionally send invoice data directly to the AEAT in real-time ("Verifactu mode")

The system creates an **auditable, immutable invoice chain** that tax authorities can verify independently, making VAT fraud significantly harder.

---

## Who Must Comply?

| Entity | Obligation | Deadline |
|--------|-----------|---------|
| Software vendors producing invoicing software | Certify software compliance | 2025 (vendors) |
| Large companies (Grupo I — sales > €6M) | Mandatory use of certified software | 2026 |
| SMEs and freelancers | Mandatory use of certified software | 2026 |
| Recipients of invoices | No action required | — |

---

## Technical Requirements

### Hash Chain

Each invoice record must include a **SHA-256 hash** computed over specific fields of the current invoice, incorporating the hash of the immediately preceding invoice. This creates a chain:

```
Invoice N Hash = SHA-256(
    NIF_Issuer +
    Invoice_Number +
    Issue_Date +
    Gross_Amount +
    Hash(Invoice N-1)   ← cryptographic link
)
```

The first invoice in a chain uses a sentinel value for the previous hash (`""` or a defined bootstrap value).

**Compliant Java example:**
```java
public String computeHash(Invoice current, String previousHash) {
    String payload = current.getIssuerId()
            + current.getInvoiceNumber()
            + current.getIssueDate()
            + current.getGrossAmount()
            + previousHash;
    return DigestUtils.sha256Hex(payload);
}
```

### QR Code

Each invoice must carry a QR code encoding a URL that points to the AEAT verification portal with the invoice's unique identifier. The URL format is defined in HAC/1177/2024:

```
https://www2.agenciatributaria.gob.es/es13/h/xxxxxxxxxx
         ?nif=B12345678
         &numserie=FACT-2026-001
         &fecha=01-01-2026
         &importe=1234.56
```

**Compliant Java example using ZXing:**
```java
public byte[] generateQrCode(Invoice invoice, String hash) {
    String url = buildAeatVerificationUrl(invoice, hash);
    QRCodeWriter writer = new QRCodeWriter();
    BitMatrix matrix = writer.encode(url, BarcodeFormat.QR_CODE, 200, 200);
    return MatrixToImageWriter.toByteArray(matrix, "PNG", new MatrixToImageConfig());
}
```

---

## What This Tool Checks

The `VERIFACTU` rule flags code that contains the word `invoice` (case-insensitive) without also containing `hash_chain` or `qr_code`.

This catches the most common pattern: invoice data objects or handler methods that were not yet updated to include the mandatory fields.

**Flagged pattern:**
```python
def create_invoice(order):
    return {"id": order.id, "amount": order.total}  # ❌ Missing hash_chain, qr_code
```

**Safe pattern:**
```python
def create_invoice(order, prev_hash):
    hash_chain = sha256(prev_hash + str(order.id))
    qr_code = generate_aeat_qr(order.id, hash_chain)
    return {"id": order.id, "amount": order.total, "hash_chain": hash_chain, "qr_code": qr_code}
```

---

## Penalties

AEAT can issue fines of **€1,000 per invoice** that does not meet the technical specification, up to a maximum of **€10,000 per year** for systematic non-compliance. Software vendors who supply non-certified software face additional liability.

---

## Official Resources

- [RD 1007/2023 (BOE)](https://www.boe.es/buscar/doc.php?id=BOE-A-2023-24976)
- [AEAT Veri*Factu Technical Specification](https://www.agenciatributaria.es/AEAT.internet/Inicio/Ayuda/Modelos__Procedimientos_y_Servicios/Ayuda_Modelo_VERI_FACTU/VERI_FACTU.shtml)
- [HAC/1177/2024 Ministerial Order (BOE)](https://www.boe.es)
