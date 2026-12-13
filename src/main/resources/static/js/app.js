/* Görsel yardımcılar; bütün iş kuralları ayrıca Java servislerinde doğrulanır. */
document.querySelectorAll('form[data-confirm]').forEach((form) => {
    form.addEventListener('submit', (event) => {
        if (!window.confirm(form.dataset.confirm)) event.preventDefault();
    });
});

const checkout = document.getElementById('checkout-form');
if (checkout) {
    const money = new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' });
    const refreshSummary = () => {
        const selected = checkout.querySelector('input[name="shipping"]:checked');
        const fee = Number(selected && selected.value === 'EXPRESS' ? checkout.dataset.express : checkout.dataset.standard);
        const subtotal = Number(checkout.dataset.subtotal);
        document.getElementById('shipping-amount').textContent = money.format(fee);
        document.getElementById('grand-total').textContent = money.format(subtotal + fee);
        const payment = checkout.querySelector('input[name="payment"]:checked');
        const failure = checkout.querySelector('input[name="simulateFailure"]');
        failure.disabled = payment && payment.value !== 'CARD';
        if (failure.disabled) failure.checked = false;
    };
    checkout.querySelectorAll('input[name="shipping"], input[name="payment"]').forEach((input) => {
        input.addEventListener('change', refreshSummary);
    });
    refreshSummary();
}

document.querySelectorAll('form[data-once="true"]').forEach((form) => {
    form.addEventListener('submit', () => {
        const button = form.querySelector('button[type="submit"]');
        if (button) {
            button.disabled = true;
            button.textContent = 'Sipariş oluşturuluyor…';
        }
    });
});

// Geri düğmesiyle tarayıcı önbelleğinden dönülürse form yeniden kullanılabilir.
window.addEventListener('pageshow', () => {
    document.querySelectorAll('form[data-once="true"] button[type="submit"]').forEach((button) => {
        button.disabled = false;
        button.textContent = 'Siparişi oluştur →';
    });
});

// Fotoğraf seçimi kaydetmeden önce önizlenir; gerçek doğrulama sunucuda yapılır.
document.querySelectorAll('[data-photo-form]').forEach((form) => {
    const input = form.querySelector('[data-photo-input]');
    const image = form.querySelector('[data-photo-image]');
    const placeholder = form.querySelector('[data-photo-placeholder]');
    const note = form.querySelector('[data-photo-note]');
    const clear = form.querySelector('[data-photo-clear]');
    const remove = form.querySelector('[data-photo-remove]');
    const currentImage = image.getAttribute('src') || '';
    let previewUrl = '';
    const restore = () => {
        if (previewUrl) { URL.revokeObjectURL(previewUrl); previewUrl = ''; }
        image.onerror = null;
        const showCurrent = Boolean(currentImage && !(remove && remove.checked));
        if (showCurrent) image.src = currentImage;
        else image.removeAttribute('src');
        image.hidden = !showCurrent;
        placeholder.hidden = showCurrent;
        note.classList.remove('danger-text');
        note.textContent = remove && remove.checked
            ? 'Kaydettiğinde mevcut fotoğraf kaldırılacak.'
            : currentImage ? 'Yeni dosya seçmezsen mevcut fotoğraf korunur.' : 'Fotoğraf seçmezsen ürün simgesi gösterilir.';
        clear.hidden = true;
    };
    input.addEventListener('change', () => {
        input.setCustomValidity('');
        restore();
        const file = input.files && input.files[0];
        if (!file) return;
        let error = '';
        if (file.size > 5 * 1024 * 1024) error = 'Fotoğraf en fazla 5 MB olabilir.';
        else if (file.type && !['image/jpeg', 'image/png'].includes(file.type)) error = 'JPG veya PNG fotoğrafı seçiniz.';
        if (error) {
            input.setCustomValidity(error);
            note.textContent = error;
            note.classList.add('danger-text');
            clear.hidden = false;
            return;
        }
        if (remove) remove.checked = false;
        previewUrl = URL.createObjectURL(file);
        image.src = previewUrl;
        image.hidden = false;
        placeholder.hidden = true;
        note.textContent = file.name + ' · Kaydedilmeye hazır';
        clear.hidden = false;
        image.onerror = () => {
            input.setCustomValidity('Fotoğraf görüntülenemedi. Geçerli bir JPG veya PNG seçiniz.');
            note.textContent = 'Fotoğraf görüntülenemedi. Geçerli bir JPG veya PNG seçiniz.';
            note.classList.add('danger-text');
            image.hidden = true;
            placeholder.hidden = false;
        };
    });
    clear.addEventListener('click', () => {
        input.value = '';
        input.setCustomValidity('');
        restore();
    });
    if (remove) remove.addEventListener('change', () => {
        input.value = '';
        input.setCustomValidity('');
        restore();
    });
    window.addEventListener('pagehide', (event) => { if (!event.persisted && previewUrl) URL.revokeObjectURL(previewUrl); });
    restore();
});
