// main.js - Motor principal de validações e interações do frontend

document.addEventListener("DOMContentLoaded", function() {

    // 1. APLICAÇÃO DE MÁSCARAS
    // Usaremos a biblioteca Inputmask (que será carregada no HTML via CDN)
    if (typeof Inputmask !== "undefined") {
        var cpfs = document.querySelectorAll("input[name='cpf'], #cpf");
        if(cpfs) Inputmask("999.999.999-99").mask(cpfs);

        var telefones = document.querySelectorAll("input[name='telefone'], #telefone");
        if(telefones) Inputmask("(99) 99999-9999").mask(telefones);
        
        var datas = document.querySelectorAll("input[name='dataNascimento'], .date-mask");
        if(datas) Inputmask("99/99/9999").mask(datas);
    }

    // 2. VALIDAÇÃO DE CPF (Matemática)
    function validaCPF(cpf) {
        cpf = cpf.replace(/[^\d]+/g, '');
        if (cpf == '') return false;
        if (cpf.length != 11 || 
            cpf == "00000000000" || cpf == "11111111111" || 
            cpf == "22222222222" || cpf == "33333333333" || 
            cpf == "44444444444" || cpf == "55555555555" || 
            cpf == "66666666666" || cpf == "77777777777" || 
            cpf == "88888888888" || cpf == "99999999999")
            return false;
        
        var add = 0;
        for (var i = 0; i < 9; i++) add += parseInt(cpf.charAt(i)) * (10 - i);
        var rev = 11 - (add % 11);
        if (rev == 10 || rev == 11) rev = 0;
        if (rev != parseInt(cpf.charAt(9))) return false;
        
        add = 0;
        for (i = 0; i < 10; i++) add += parseInt(cpf.charAt(i)) * (11 - i);
        rev = 11 - (add % 11);
        if (rev == 10 || rev == 11) rev = 0;
        if (rev != parseInt(cpf.charAt(10))) return false;
        return true;
    }

    // 3. VALIDAÇÃO DE FORMULÁRIOS ESTILO BOOTSTRAP
    var forms = document.querySelectorAll('.needs-validation');
    Array.prototype.slice.call(forms).forEach(function (form) {
        form.addEventListener('submit', function (event) {
            let valid = true;
            
            // Validar CPF específico antes do submit
            var inputCpf = form.querySelector("input[name='cpf'], #cpf");
            if (inputCpf) {
                if(!validaCPF(inputCpf.value)) {
                    inputCpf.setCustomValidity("CPF Inválido");
                    valid = false;
                } else {
                    inputCpf.setCustomValidity("");
                }
            }

            if (!form.checkValidity() || !valid) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        }, false);
    });

    // 4. INTERCEPTAÇÃO DE POPUPS (SweetAlert2)
    // Para todos os botões que tenham a classe 'btn-excluir' ou 'btn-cancelar'
    var deleteButtons = document.querySelectorAll('.btn-excluir, .btn-danger, [title="Excluir"], [title="Cancelar"]');
    deleteButtons.forEach(function(btn) {
        // Se o botão não for de submit direto, interceptamos
        if(btn.type !== 'submit' && !btn.closest('form')) {
            btn.addEventListener('click', function(e) {
                e.preventDefault();
                var actionUrl = this.getAttribute('href') || this.getAttribute('th:href');
                
                if (typeof Swal !== "undefined") {
                    Swal.fire({
                        title: 'Você tem certeza?',
                        text: "Esta ação não poderá ser desfeita!",
                        icon: 'warning',
                        showCancelButton: true,
                        confirmButtonColor: '#d33',
                        cancelButtonColor: '#6c757d',
                        confirmButtonText: 'Sim, excluir!',
                        cancelButtonText: 'Cancelar'
                    }).then((result) => {
                        if (result.isConfirmed) {
                            if(actionUrl && actionUrl !== '#') {
                                window.location.href = actionUrl;
                            } else {
                                Swal.fire('Excluído!', 'Ação realizada com sucesso.', 'success');
                            }
                        }
                    });
                }
            });
        }
    });

});
