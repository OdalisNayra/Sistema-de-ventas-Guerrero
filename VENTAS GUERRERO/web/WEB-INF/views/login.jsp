<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Tienda Guerrero | Ingreso al sistema</title>

    <style>
        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
        }

        body {
            min-height: 100vh;
            font-family: Arial, Helvetica, sans-serif;
            background:
                radial-gradient(circle at top right, rgba(32, 170, 75, 0.18), transparent 28%),
                radial-gradient(circle at bottom left, rgba(12, 67, 130, 0.12), transparent 30%),
                #f5f8f6;

            display: flex;
            align-items: center;
            justify-content: center;
            padding: 25px;
        }

        .login-container {
            width: 100%;
            max-width: 430px;
        }

        .login-card {
            background: #ffffff;
            border-radius: 20px;
            padding: 38px 34px;
            box-shadow: 0 14px 40px rgba(0, 0, 0, 0.10);
            border: 1px solid #e5ece7;
        }

        .brand {
            text-align: center;
            margin-bottom: 28px;
        }

        .brand-icon {
            width: 72px;
            height: 72px;
            margin: 0 auto 14px;

            background: linear-gradient(135deg, #149447, #29b85f);
            color: white;

            border-radius: 20px;

            display: flex;
            align-items: center;
            justify-content: center;

            font-size: 34px;

            box-shadow: 0 9px 22px rgba(20, 148, 71, 0.25);
        }

        .brand h1 {
            color: #103b72;
            font-size: 27px;
            margin-bottom: 5px;
        }

        .brand p {
            color: #159447;
            font-size: 13px;
            font-weight: bold;
            letter-spacing: 2px;
            text-transform: uppercase;
        }

        .login-title {
            text-align: center;
            margin-bottom: 28px;
        }

        .login-title h2 {
            color: #182433;
            font-size: 22px;
            margin-bottom: 7px;
        }

        .login-title span {
            color: #78838e;
            font-size: 14px;
        }

        .field {
            margin-bottom: 19px;
        }

        label {
            display: block;
            margin-bottom: 7px;
            color: #273746;
            font-size: 14px;
            font-weight: bold;
        }

        input[type="text"],
        input[type="password"] {
            width: 100%;
            padding: 13px 15px;

            border: 1px solid #d5ded8;
            border-radius: 10px;

            font-size: 15px;
            outline: none;

            transition: all 0.2s ease;
            background: #fbfcfb;
        }

        input[type="text"]:focus,
        input[type="password"]:focus {
            border-color: #169447;
            background: #ffffff;
            box-shadow: 0 0 0 4px rgba(22, 148, 71, 0.10);
        }

        .btn {
            width: 100%;
            border: none;
            border-radius: 10px;

            padding: 13px;

            background: linear-gradient(135deg, #148b42, #1eaa52);
            color: white;

            font-size: 16px;
            font-weight: bold;

            cursor: pointer;

            transition: all 0.2s ease;
        }

        .btn:hover {
            transform: translateY(-1px);
            box-shadow: 0 8px 18px rgba(20, 139, 66, 0.25);
        }

        .error {
            margin-top: 16px;
            padding: 10px 12px;

            background: #fff0f0;
            border: 1px solid #f3c7c7;

            color: #b42318;

            border-radius: 8px;
            font-size: 14px;
            text-align: center;
        }

        .footer-login {
            text-align: center;
            margin-top: 25px;

            color: #89928d;
            font-size: 12px;
        }

        .security {
            margin-top: 18px;
            padding-top: 16px;

            border-top: 1px solid #edf1ee;

            color: #718078;
            font-size: 12px;
            text-align: center;
        }

        @media (max-width: 500px) {
            .login-card {
                padding: 30px 22px;
            }

            .brand h1 {
                font-size: 24px;
            }
        }
    </style>
</head>

<body>

    <div class="login-container">

        <div class="login-card">

            <div class="brand">

                <div class="brand-icon">
                    🛒
                </div>

                <h1>Tienda Guerrero</h1>

                <p>Tu compra, nuestra pasión</p>

            </div>


            <div class="login-title">

                <h2>Ingreso al sistema</h2>

                <span>
                    Ingresa tus credenciales para continuar
                </span>

            </div>


            <form method="post"
                  action="${pageContext.request.contextPath}/login">

                <div class="field">

                    <label for="usuario">
                        Usuario
                    </label>

                    <input
                        type="text"
                        id="usuario"
                        name="usuario"
                        placeholder="Ingresa tu usuario"
                        required
                        autofocus
                    />

                </div>


                <div class="field">

                    <label for="password">
                        Contraseña
                    </label>

                    <input
                        type="password"
                        id="password"
                        name="password"
                        placeholder="Ingresa tu contraseña"
                        required
                    />

                </div>


                <button
                    class="btn"
                    type="submit">
                    Ingresar al sistema
                </button>


                <c:if test="${not empty requestScope.error}">

                    <p class="error">
                        ${requestScope.error}
                    </p>

                </c:if>


            </form>


            <div class="security">
                Acceso exclusivo para usuarios autorizados
            </div>

        </div>


        <div class="footer-login">
            © 2026 Tienda Guerrero · Sistema de Ventas
        </div>

    </div>

</body>
</html>