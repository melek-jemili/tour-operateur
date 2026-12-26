# Services lances au prealable (hotel, vol, paiement, booking).
# Usage : powershell -ExecutionPolicy Bypass -File .\test-booking.ps1
$j = "application/json"
$h = (Invoke-RestMethod "http://localhost:8081/hotel/list?size=100") | Sort-Object nombreChambres -Descending | Select-Object -First 1
$type = if ($h.typeChambre) { $h.typeChambre } else { $h.chambre }
$compte = "C-" + (Get-Random)
Invoke-RestMethod -Method Post "http://localhost:8083/comptes" -ContentType $j -Body (@{numero=$compte; solde=1000} | ConvertTo-Json) | Out-Null

function Book($titre, $montant, $hotel) {
  $body = @{hotelId=$hotel; flightId="TU123"; amount=$montant; compte=$compte; typeChambre=$type
    nombreChambres=1; nombrePersonnes=1; nombreSieges=1
    dateDebut=(Get-Date).AddDays(30).ToString("yyyy-MM-dd")
    dateFin=(Get-Date).AddDays(32).ToString("yyyy-MM-dd")} | ConvertTo-Json
  Write-Host "`n== $titre"
  try { Invoke-RestMethod -Method Post "http://localhost:8080/bookings" -ContentType $j -Body $body | ConvertTo-Json }
  catch { $_.ErrorDetails.Message }
}

Book "Succes (attendu CONFIRMED)" 200 $h.reference
Book "Paiement refuse (attendu CANCELLED)" 99999 $h.reference
Book "Hotel inconnu (attendu CANCELLED)" 200 "HOTEL-0"
Write-Host "`n== Solde (attendu 800)"
(Invoke-RestMethod "http://localhost:8083/comptes/$compte").solde
