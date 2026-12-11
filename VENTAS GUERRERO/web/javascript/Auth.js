// Auth.js - login real por AJAX + header dinámico
(function () {

  // =========================================================
  // ACTUALIZAR HEADER SEGÚN LA SESIÓN
  // =========================================================
  async function refreshHeader() {

    const adminMenu = document.getElementById("navAdmin");
    const btnLogin  = document.getElementById("btnLogin");

    try {

      const r = await fetch("./api/session", {
        method: "GET",
        credentials: "same-origin",
        cache: "no-store"
      });

      const s = r.ok
        ? await r.json()
        : {
            logged: false,
            isAdmin: false,
            isTrabajador: false
          };


      // -----------------------------------------
      // Menú de administración
      // Solo visible para ADMIN
      // -----------------------------------------
      if (adminMenu) {
        adminMenu.style.display =
          (s.logged && s.isAdmin) ? "" : "none";
      }


      // -----------------------------------------
      // Botón de login / logout
      // -----------------------------------------
      if (btnLogin) {

        if (s.logged) {

          btnLogin.innerHTML =
            '<i class="bi bi-box-arrow-right me-2"></i> Cerrar sesión';

          btnLogin.classList.remove("btn-outline-success");
          btnLogin.classList.add("btn-danger");

          btnLogin.href = "logout";

          btnLogin.removeAttribute("data-bs-toggle");
          btnLogin.removeAttribute("data-bs-target");

        } else {

          btnLogin.innerHTML =
            '<i class="bi bi-person me-2"></i> Iniciar sesión';

          btnLogin.classList.add("btn-outline-success");
          btnLogin.classList.remove("btn-danger");

          btnLogin.href = "#";

          btnLogin.setAttribute(
            "data-bs-toggle",
            "modal"
          );

          btnLogin.setAttribute(
            "data-bs-target",
            "#loginModal"
          );
        }
      }

    } catch (error) {

      console.error(
        "Error consultando la sesión:",
        error
      );

      if (adminMenu) {
        adminMenu.style.display = "none";
      }
    }
  }


  // =========================================================
  // CONFIGURAR LOGIN DEL MODAL
  // =========================================================
  function setupModalLogin() {

    const form =
      document.getElementById("loginForm");

    if (!form) return;


    const alertBox =
      document.getElementById("loginError");

    const spinner =
      document.getElementById("loginSpinner");

    const pass =
      document.getElementById("loginPass");

    const usuario =
      document.getElementById("loginUsuario");

    const toggle =
      document.getElementById("togglePass");


    // =====================================================
    // MOSTRAR / OCULTAR CONTRASEÑA
    // =====================================================
    if (toggle && pass) {

      toggle.addEventListener(
        "click",
        () => {

          pass.type =
            pass.type === "password"
              ? "text"
              : "password";


          toggle.innerHTML =
            `<i class="bi ${
              pass.type === "password"
                ? "bi-eye"
                : "bi-eye-slash"
            }"></i>`;
        }
      );
    }


    // =====================================================
    // LOGIN AJAX
    // =====================================================
    form.addEventListener(
      "submit",
      async (ev) => {

        ev.preventDefault();


        // -----------------------------------------
        // Validaciones HTML
        // -----------------------------------------
        if (!form.checkValidity()) {

          form.reportValidity();

          return;
        }


        // -----------------------------------------
        // Limpiar mensaje anterior
        // -----------------------------------------
        if (alertBox) {

          alertBox.classList.add("d-none");

          alertBox.textContent = "";
        }


        // -----------------------------------------
        // Mostrar spinner
        // -----------------------------------------
        if (spinner) {

          spinner.classList.remove("d-none");
        }


        try {

          // =====================================
          // DATOS DEL FORMULARIO
          // =====================================
          const datos =
            new URLSearchParams();

          datos.append(
            "usuario",
            usuario.value.trim()
          );

          datos.append(
            "password",
            pass.value
          );


          // =====================================
          // MISMO /login QUE USA login.jsp
          // =====================================
          const res = await fetch(
            form.action,
            {
              method: "POST",

              headers: {

                "X-Requested-With":
                  "XMLHttpRequest",

                "Accept":
                  "application/json",

                "Content-Type":
                  "application/x-www-form-urlencoded;charset=UTF-8"
              },

              body:
                datos.toString(),

              credentials:
                "same-origin"
            }
          );


          // =====================================
          // LEER RESPUESTA
          // =====================================
          let data = {};

          try {

            data =
              await res.json();

          } catch (error) {

            console.error(
              "La respuesta no es JSON:",
              error
            );
          }


          // =====================================
          // LOGIN CORRECTO
          // =====================================
          if (
            res.ok &&
            data.ok
          ) {

            // Cerrar modal
            const modalEl =
              document.getElementById(
                "loginModal"
              );

            if (modalEl) {

              bootstrap.Modal
                .getOrCreateInstance(
                  modalEl
                )
                .hide();
            }


            // Limpiar formulario
            form.reset();


            // Actualizar sesión/header
            await refreshHeader();


            // Redirigir
            if (data.redirect) {

              window.location.href =
                data.redirect;

            } else {

              window.location.reload();
            }

          } else {

            // =================================
            // LOGIN INCORRECTO
            // =================================
            const msg =
              data &&
              data.error

                ? data.error

                : "No se pudo iniciar sesión.";


            if (alertBox) {

              alertBox.textContent =
                msg;

              alertBox.classList.remove(
                "d-none"
              );
            }
          }

        } catch (error) {

          console.error(
            "Error durante el login:",
            error
          );


          if (alertBox) {

            alertBox.textContent =
              "Error de conexión. Inténtalo nuevamente.";

            alertBox.classList.remove(
              "d-none"
            );
          }

        } finally {

          // -----------------------------------
          // Ocultar spinner
          // -----------------------------------
          if (spinner) {

            spinner.classList.add(
              "d-none"
            );
          }
        }
      }
    );
  }


  // =========================================================
  // INICIALIZACIÓN
  // =========================================================
  function initAuth() {

    refreshHeader();

    setupModalLogin();
  }


  if (
    document.readyState ===
    "loading"
  ) {

    document.addEventListener(
      "DOMContentLoaded",
      initAuth
    );

  } else {

    initAuth();
  }


  // =========================================================
  // OPCIONAL:
  // permitir actualizar sesión desde otros scripts
  // =========================================================
  window.refreshHeader =
    refreshHeader;

})();