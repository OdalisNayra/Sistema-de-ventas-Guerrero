// ===============================
//  Catálogo por categorías (Guerrero)
//  Click en offcanvas -> filtra productos en la misma página
// ===============================
(function () {
  const Catalog = {
    'Abarrotes': [
      { id:'ab-1', sku:'ABAR001', brand:'COSTEÑO',
        name:'Arroz Extra COSTEÑO Bolsa 750 g',
        img:'imagenes/abarrotes/arroz-costeno-750.png',
        priceNow:4.80, priceOld:4.90 },

      { id:'ab-2', sku:'ABAR002', brand:'PRIMOR',
        name:'Aceite Vegetal Premium PRIMOR 900 ml',
        img:'imagenes/abarrotes/aceite-primor-900.png',
        priceNow:9.20, priceOld:11.20 },

      { id:'ab-3', sku:'ABAR003', brand:"BELL'S",
        name:"Azúcar Rubia BELL'S Bolsa 2 Kg",
        img:'imagenes/abarrotes/azucar-bells-2kg.png',
        priceNow:8.70 },

      { id:'ab-4', sku:'ABAR004', brand:'SAN JORGE',
        name:'Galletas de Soda SAN JORGE 6+1',
        img:'imagenes/abarrotes/galletas-sanj-6x1.png',
        priceNow:4.90 }
    ],

    'Bebidas': [
      { id:'be-1', sku:'BEBI001', brand:'COCA-COLA',
        name:'Gaseosa Coca-Cola 1.5 L',
        img:'imagenes/bebidas/coca-15.png',
        priceNow:7.50, priceOld:8.00 },

      { id:'be-2', sku:'BEBI002', brand:'INCA KOLA',
        name:'Inca Kola 1.5 L',
        img:'imagenes/bebidas/inca-15.png',
        priceNow:7.30, priceOld:7.80 },

      { id:'be-3', sku:'BEBI003', brand:'CIELO',
        name:'Agua Mineral CIELO 2.5 L',
        img:'imagenes/bebidas/cielo-25.png',
        priceNow:4.20 },

      { id:'be-4', sku:'BEBI004', brand:'FRUGOS',
        name:'Jugo FRUGOS 1 L Durazno',
        img:'imagenes/bebidas/frugos-1l.png',
        priceNow:5.90, priceOld:6.50 }
    ],

    'Carnes, Aves y Pescados': [
      { id:'ca-1', sku:'CARNE001', brand:'CAMPO',
        name:'Pechuga de pollo 1 Kg (bandeja)',
        img:'imagenes/carnes/pechuga-1kg.png',
        priceNow:16.90 },

      { id:'ca-2', sku:'CARNE002', brand:'CAMPO',
        name:'Carne molida 500 g',
        img:'imagenes/carnes/molinada-500.png',
        priceNow:13.50 },

      { id:'ca-3', sku:'CARNE003', brand:'MAR',
        name:'Filete de Merluza 500 g (congelado)',
        img:'imagenes/carnes/merluza-500.png',
        priceNow:14.90 },

      { id:'ca-4', sku:'CARNE004', brand:'CERDO',
        name:'Chuleta de cerdo 1 Kg',
        img:'imagenes/carnes/chuleta-1kg.png',
        priceNow:19.90 }
    ],

    'Frutas y Verduras': [
      { id:'fv-1', sku:'FRVE001', brand:'CAMPO',
        name:'Plátano de Isla 1 Kg',
        img:'imagenes/vegetales/platano-1kg.png',
        priceNow:4.80 },

      { id:'fv-2', sku:'FRVE002', brand:'CAMPO',
        name:'Manzana Royal 1 Kg',
        img:'imagenes/vegetales/manzana-1kg.png',
        priceNow:6.90, priceOld:7.50 },

      { id:'fv-3', sku:'FRVE003', brand:'CAMPO',
        name:'Papa Canchan 1 Kg',
        img:'imagenes/vegetales/papa-canchan-1kg.png',
        priceNow:3.20 },

      { id:'fv-4', sku:'FRVE004', brand:'CAMPO',
        name:'Cebolla Roja 1 Kg',
        img:'imagenes/vegetales/cebolla-1kg.png',
        priceNow:2.90 }
    ],

    'Lácteos y Huevos': [
      { id:'la-1', sku:'LACT001', brand:'GLORIA',
        name:'Leche Evaporada GLORIA 400 g',
        img:'imagenes/lacteos/leche-gloria-400.png',
        priceNow:4.20, priceOld:4.50 },

      { id:'la-2', sku:'LACT002', brand:'LAIVE',
        name:'Yogurt Batido LAIVE Fresa 1 L',
        img:'imagenes/lacteos/yogurt-laive-1l.png',
        priceNow:9.90 },

      { id:'la-3', sku:'LACT003', brand:'BONLE',
        name:'Queso Bonlé Edam 250 g',
        img:'imagenes/lacteos/queso-bonle-250.png',
        priceNow:10.90, priceOld:11.90 },

      { id:'la-4', sku:'LACT004', brand:'GRANJA',
        name:'Huevo de gallina A x 15 und',
        img:'imagenes/lacteos/huevos-15.png',
        priceNow:9.50 }
    ],

    'Panadería y Pastelería': [
      { id:'pa-1', sku:'PANA001', brand:'BIMBO',
        name:'Pan de Molde BIMBO Blanco 630 g',
        img:'imagenes/panaderia/pan-bimbo-630.png',
        priceNow:8.90, priceOld:9.50 },

      { id:'pa-2', sku:'PANA002', brand:'BIMBO',
        name:'Pan Integral BIMBO 600 g',
        img:'imagenes/panaderia/pan-integral-bimbo.png',
        priceNow:9.90 },

      { id:'pa-3', sku:'PANA003', brand:'ARTESAN',
        name:'Baguette Artesanal 250 g',
        img:'imagenes/panaderia/baguette-250.png',
        priceNow:4.50 },

      { id:'pa-4', sku:'PANA004', brand:'DULZURA',
        name:'Queque Vainilla 450 g',
        img:'imagenes/panaderia/queque-450.png',
        priceNow:7.80, priceOld:8.50 }
    ],

    'Limpieza': [
      { id:'li-1', sku:'LIMP001', brand:'ACE',
        name:'Detergente ACE 800 g',
        img:'imagenes/limpieza/ace-800.png',
        priceNow:7.20, priceOld:7.80 },

      { id:'li-2', sku:'LIMP002', brand:'SAPOLIO',
        name:'Lavavajillas SAPOLIO 1 L',
        img:'imagenes/limpieza/sapolio-1l.png',
        priceNow:6.50 },

      { id:'li-3', sku:'LIMP003', brand:'CLOROX',
        name:'Lejía CLOROX 2 L',
        img:'imagenes/limpieza/clorox-2l.png',
        priceNow:5.40 },

      { id:'li-4', sku:'LIMP004', brand:'ELITE',
        name:'Papel Higiénico ELITE 12 rollos',
        img:'imagenes/limpieza/elite-12.png',
        priceNow:15.90, priceOld:17.50 }
    ],

    'Cuidado Personal y Salud': [
      { id:'cp-1', sku:'CUID001', brand:'COLGATE',
        name:'Pasta Dental COLGATE Triple Acción 90 g',
        img:'imagenes/cuidado/colgate-90.png',
        priceNow:4.20 },

      { id:'cp-2', sku:'CUID002', brand:'H&S',
        name:'Shampoo Head&Shoulders 375 ml',
        img:'imagenes/cuidado/hs-375.png',
        priceNow:16.90, priceOld:18.90 },

      { id:'cp-3', sku:'CUID003', brand:'NIVEA',
        name:'Crema Corporal NIVEA Soft 400 ml',
        img:'imagenes/cuidado/nivea-soft-400.png',
        priceNow:25.50 },

      { id:'cp-4', sku:'CUID004', brand:'NOSOTRAS',
        name:'Toallas Higiénicas 10 und',
        img:'imagenes/cuidado/nosotras-10.png',
        priceNow:5.80 }
    ],
  };

  function renderCategoriasList(ulId='listCategorias'){
    const ul = document.getElementById(ulId);
    if(!ul) return;
    const names = Object.keys(Catalog);
    ul.innerHTML = [
      '<li class="list-group-item d-flex justify-content-between align-items-center" data-cat="*">' +
      '  <span class="list-left"><span class="list-ico me-2">🛒</span><span class="fw-semibold">Todas las categorías</span></span>' +
      '  <i class="bi bi-chevron-right list-chevron"></i></li>',
      ...names.map(label => `
        <li class="list-group-item d-flex justify-content-between align-items-center" data-cat="${label}">
          <span class="list-left"><span class="list-ico me-2">🛒</span><span class="fw-semibold">${label}</span></span>
          <i class="bi bi-chevron-right list-chevron"></i>
        </li>
      `)
    ].join('');
  }

  const ALL_PRODUCTS = Object.entries(Catalog)
    .flatMap(([label, items]) => items.map(p => ({ ...p, category: label })));

  window.Catalog = Catalog;
  window.ALL_PRODUCTS = ALL_PRODUCTS;
  window.renderCategoriasList = renderCategoriasList;
  window.getProductsByCategory = (label) => {
    if (!label || label === '*' || label === 'Todos' || label === 'Todas las categorías') return ALL_PRODUCTS;
    return ALL_PRODUCTS.filter(p => p.category === label);
  };
})();

