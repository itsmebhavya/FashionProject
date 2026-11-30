<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Checkout - Fashion Project</title>
    <style>
        body { font-family: Arial, sans-serif; background-color: #f8f9fa; margin: 0; padding: 20px; }
        .container { max-width: 650px; background: white; padding: 30px; margin: auto; border-radius: 8px; box-shadow: 0 4px 10px rgba(0,0,0,0.1); }
        h2, h3 { color: #333; margin-top: 0; }
        .section-header { display: flex; justify-content: space-between; align-items: center; margin-top: 20px; margin-bottom: 10px; }
        .manage-link { font-size: 13px; color: #007bff; text-decoration: none; font-weight: bold; }
        .manage-link:hover { text-decoration: underline; }
        .saved-addresses { display: flex; flex-direction: column; gap: 10px; margin-bottom: 18px; }
        .address-option {
            display: flex;
            align-items: flex-start;
            gap: 10px;
            border: 1px solid #d9dee3;
            border-radius: 6px;
            padding: 12px;
            cursor: pointer;
            background: #fcfdfd;
            font-weight: normal;
        }
        .address-option.selected { border-color: #007bff; background: #f1f8ff; }
        .address-option input[type="radio"] { margin-top: 4px; }
        .address-meta { font-size: 13px; color: #555; line-height: 1.45; }
        .default-badge {
            display: inline-block;
            background: #e7f3ff;
            color: #0056b3;
            font-size: 11px;
            font-weight: bold;
            padding: 2px 7px;
            border-radius: 10px;
            margin-left: 6px;
        }
        .form-group { margin-bottom: 15px; }
        label { display: block; font-weight: bold; margin-bottom: 5px; color: #555; }
        input[type="text"], select { width: 100%; padding: 10px; border: 1px solid #ccc; border-radius: 4px; box-sizing: border-box; }
        .checkbox-row { display: flex; align-items: center; gap: 8px; margin-bottom: 14px; font-size: 14px; color: #444; }
        .checkbox-row input[type="checkbox"] { width: auto; }
        .btn-submit { background-color: #28a745; color: white; padding: 12px 20px; border: none; border-radius: 4px; cursor: pointer; width: 100%; font-size: 16px; font-weight: bold; }
        .btn-submit:hover { background-color: #218838; }
        .total-box { font-size: 18px; font-weight: bold; margin: 20px 0; color: #d9534f; }

        /* QR Code Scanner Box Styling */
        #upiScannerBox {
            display: none;
            background: #f1f8ff;
            border: 2px dashed #007bff;
            padding: 20px;
            text-align: center;
            border-radius: 6px;
            margin-bottom: 20px;
        }
        #upiScannerBox img {
            width: 160px;
            height: 160px;
            margin-top: 10px;
            border-radius: 4px;
        }
    </style>
</head>
<body>

<div class="container">
    <h2>Secure Checkout</h2>

    <c:if test="${not empty errorMessage}">
        <div style="color: #a94442; background: #f2dede; border: 1px solid #ebccd1; padding: 10px 14px; border-radius: 4px; margin-bottom: 15px; font-weight: bold;">
            ${errorMessage}
        </div>
    </c:if>

    <form action="${pageContext.request.contextPath}/checkout" method="post">
        <c:forEach var="itemId" items="${selectedCartItemIds}">
            <input type="hidden" name="selectedCartItemIds" value="${itemId}">
        </c:forEach>

        <div class="section-header">
            <h3 style="margin: 0;">Delivery Address</h3>
            <a href="${pageContext.request.contextPath}/addresses" class="manage-link">Manage Saved Addresses</a>
        </div>

        <c:if test="${not empty savedAddresses}">
            <div class="saved-addresses">
                <c:forEach var="addr" items="${savedAddresses}" varStatus="st">
                    <c:set var="countryVal" value="${not empty addr.country ? addr.country : 'India'}" />
                    <label class="address-option ${addr.defaultAddress ? 'selected' : ''}" id="addrCard_${addr.addressId}">
                        <input type="radio" name="selectedAddressId" value="${addr.addressId}"
                               ${addr.defaultAddress ? 'checked' : ''}
                               onchange="selectSavedAddress(this)"
                               data-name="${addr.fullName}"
                               data-phone="${addr.phone}"
                               data-line1="${addr.addressLine1}"
                               data-line2="${addr.addressLine2}"
                               data-city="${addr.city}"
                               data-state="${addr.state}"
                               data-pincode="${addr.pincode}"
                               data-country="${countryVal}">
                        <span class="address-meta">
                            <strong>${addr.fullName}</strong>
                            <c:if test="${addr.defaultAddress}">
                                <span class="default-badge">Default</span>
                            </c:if>
                            <span style="display:block;">${addr.phone}</span>
                            <span style="display:block;">
                                ${addr.addressLine1}<c:if test="${not empty addr.addressLine2}">, ${addr.addressLine2}</c:if>
                            </span>
                            <span style="display:block;">
                                ${addr.city}, ${addr.state} - ${addr.pincode}, ${countryVal}
                            </span>
                        </span>
                    </label>
                </c:forEach>

                <label class="address-option" id="addrCard_new">
                    <input type="radio" name="selectedAddressId" value="new" onchange="selectNewAddress(this)">
                    <span class="address-meta">
                        <strong>+ Deliver to a different / new address</strong>
                    </span>
                </label>
            </div>
        </c:if>

        <div id="addressFieldsBlock">
            <div class="form-group">
                <label>Full Name:</label>
                <input type="text" id="deliveryName" name="deliveryName" value="${loggedInUser.name}" required>
            </div>

            <div class="form-group">
                <label>Phone Number:</label>
                <input type="text" id="deliveryPhone" name="deliveryPhone" value="${loggedInUser.phone}" required>
            </div>

            <div class="form-group">
                <label>Address Line 1:</label>
                <input type="text" id="deliveryAddressLine1" name="deliveryAddressLine1" value="${loggedInUser.addressLine1}" required>
            </div>

            <div class="form-group">
                <label>Address Line 2 (Optional):</label>
                <input type="text" id="deliveryAddressLine2" name="deliveryAddressLine2" value="${loggedInUser.addressLine2}">
            </div>

            <div class="form-group">
                <label>City:</label>
                <input type="text" id="deliveryCity" name="deliveryCity" value="${loggedInUser.city}" required>
            </div>

            <div class="form-group">
                <label>State:</label>
                <input type="text" id="deliveryState" name="deliveryState" value="${loggedInUser.state}" required>
            </div>

            <div class="form-group">
                <label>Pincode:</label>
                <input type="text" id="deliveryPincode" name="deliveryPincode" value="${loggedInUser.pincode}" required>
            </div>

            <div class="form-group">
                <label>Country:</label>
                <input type="text" id="deliveryCountry" name="deliveryCountry" value="India" required>
            </div>

            <div id="saveNewAddressRow" class="checkbox-row">
                <input type="checkbox" id="saveAddress" name="saveAddress" value="true">
                <label for="saveAddress" style="margin: 0; font-weight: normal; cursor: pointer;">Save this address to my address book</label>
            </div>
        </div>

        <h3>Payment Method</h3>
        <div class="form-group">
            <select name="paymentMethod" id="paymentMethodSelect" onchange="toggleUpiScanner()">
                <option value="UPI">UPI</option>
                <option value="COD">Cash on Delivery</option>
                <option value="Credit Card">Credit Card</option>
            </select>
        </div>

        <!-- UPI QR Code Scanner & Transaction ID Box -->
        <div id="upiScannerBox">
            <p style="font-weight: bold; color: #0056b3; margin-bottom: 5px;">Scan QR Code to Pay via UPI</p>
            <p style="font-size: 13px; color: #555;">Use Google Pay, PhonePe, Paytm, or any UPI app</p>
            <img src="https://api.qrserver.com/v1/create-qr-code/?size=160x160&data=upi://pay?pa=fashionproject@upi&pn=FashionProject&am=${cartTotal}&cu=INR" alt="UPI QR Code">
            <p style="font-size: 12px; color: #666; margin-top: 8px;">UPI ID: <b>fashionproject@upi</b></p>

            <div style="margin-top: 15px; text-align: left;">
                <label style="font-size: 13px; font-weight: bold; color: #333; margin-bottom: 5px;">UPI Transaction ID / UTR Number:</label>
                <input type="text" name="upiTransactionId" placeholder="Enter 12-digit UTR number after payment" style="width: 100%; padding: 9px; border: 1px solid #ccc; border-radius: 4px; box-sizing: border-box;">
            </div>
        </div>

        <div class="total-box">
            Total Amount: ₹${cartTotal}
        </div>

        <button type="submit" class="btn-submit">Place Order &amp; Send Notifications</button>
    </form>
</div>

<script>
    function highlightSelectedCard(radio) {
        document.querySelectorAll('.address-option').forEach(function(el) {
            el.classList.remove('selected');
        });
        if (radio && radio.closest('.address-option')) {
            radio.closest('.address-option').classList.add('selected');
        }
    }

    function selectSavedAddress(radio) {
        highlightSelectedCard(radio);
        document.getElementById('deliveryName').value = radio.dataset.name || '';
        document.getElementById('deliveryPhone').value = radio.dataset.phone || '';
        document.getElementById('deliveryAddressLine1').value = radio.dataset.line1 || '';
        document.getElementById('deliveryAddressLine2').value = radio.dataset.line2 || '';
        document.getElementById('deliveryCity').value = radio.dataset.city || '';
        document.getElementById('deliveryState').value = radio.dataset.state || '';
        document.getElementById('deliveryPincode').value = radio.dataset.pincode || '';
        document.getElementById('deliveryCountry').value = radio.dataset.country || 'India';
        document.getElementById('saveNewAddressRow').style.display = 'none';
    }

    function selectNewAddress(radio) {
        highlightSelectedCard(radio);
        document.getElementById('deliveryName').value = '';
        document.getElementById('deliveryPhone').value = '';
        document.getElementById('deliveryAddressLine1').value = '';
        document.getElementById('deliveryAddressLine2').value = '';
        document.getElementById('deliveryCity').value = '';
        document.getElementById('deliveryState').value = '';
        document.getElementById('deliveryPincode').value = '';
        document.getElementById('deliveryCountry').value = 'India';
        var saveRow = document.getElementById('saveNewAddressRow');
        saveRow.style.display = 'flex';
        document.getElementById('saveAddress').checked = true;
    }

    function toggleUpiScanner() {
        var paymentSelect = document.getElementById('paymentMethodSelect');
        var upiBox = document.getElementById('upiScannerBox');
        if (paymentSelect.value === 'UPI') {
            upiBox.style.display = 'block';
        } else {
            upiBox.style.display = 'none';
        }
    }

    window.onload = function() {
        toggleUpiScanner();
        var checkedRadio = document.querySelector('input[name="selectedAddressId"]:checked');
        if (checkedRadio) {
            if (checkedRadio.value === 'new') {
                selectNewAddress(checkedRadio);
            } else {
                selectSavedAddress(checkedRadio);
            }
        } else {
            var firstSaved = document.querySelector('input[name="selectedAddressId"]:not([value="new"])');
            if (firstSaved) {
                firstSaved.checked = true;
                selectSavedAddress(firstSaved);
            } else {
                document.getElementById('saveNewAddressRow').style.display = 'flex';
            }
        }
    };
</script>

</body>
</html>