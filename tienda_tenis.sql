-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1:3307
-- Tiempo de generación: 13-12-2026 a las 19:57:58
-- Versión del servidor: 10.11.16-MariaDB
-- Versión de PHP: 8.3.36

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `tienda_tenis`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `carrito_armado`
--

CREATE TABLE `carrito_armado` (
  `id` bigint(20) NOT NULL,
  `goma_derecha_id` bigint(20) NOT NULL,
  `goma_reves_id` bigint(20) NOT NULL,
  `madero_id` bigint(20) NOT NULL,
  `costo_servicio` decimal(12,0) NOT NULL CHECK (`costo_servicio` >= 0),
  `descuento_pct` decimal(5,2) NOT NULL CHECK (`descuento_pct` between 0 and 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `carrito_control`
--

CREATE TABLE `carrito_control` (
  `id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `carrito_control`
--

INSERT INTO `carrito_control` (`id`) VALUES
(1);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `carrito_producto`
--

CREATE TABLE `carrito_producto` (
  `producto_id` bigint(20) NOT NULL,
  `cantidad` int(11) NOT NULL CHECK (`cantidad` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `carrito_producto`
--

INSERT INTO `carrito_producto` (`producto_id`, `cantidad`) VALUES
(4, 1);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `marca`
--

CREATE TABLE `marca` (
  `id` bigint(20) NOT NULL,
  `nombre` varchar(80) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `marca`
--

INSERT INTO `marca` (`id`, `nombre`) VALUES
(1, 'Marca Demo');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `producto`
--

CREATE TABLE `producto` (
  `id` bigint(20) NOT NULL,
  `sku` varchar(36) NOT NULL,
  `marca_id` bigint(20) NOT NULL,
  `nombre` varchar(120) NOT NULL,
  `tipo` varchar(16) NOT NULL CHECK (`tipo` in ('GOMA','MADERO','ACCESORIO')),
  `color` varchar(32) DEFAULT NULL,
  `precio` decimal(12,0) NOT NULL CHECK (`precio` > 0),
  `stock` int(11) NOT NULL CHECK (`stock` >= 0)
) ;

--
-- Volcado de datos para la tabla `producto`
--

INSERT INTO `producto` (`id`, `sku`, `marca_id`, `nombre`, `tipo`, `color`, `precio`, `stock`) VALUES
(1, 'DEMO-G01', 1, 'Goma de ataque', 'GOMA', 'Negro', 18000, 10),
(2, 'DEMO-G02', 1, 'Goma de control', 'GOMA', 'Rojo', 16000, 10),
(3, 'DEMO-M01', 1, 'Madero de cinco capas', 'MADERO', NULL, 25000, 6),
(4, 'DEMO-A01', 1, 'Funda', 'ACCESORIO', NULL, 5000, 15);

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `carrito_armado`
--
ALTER TABLE `carrito_armado`
  ADD PRIMARY KEY (`id`),
  ADD KEY `goma_derecha_id` (`goma_derecha_id`),
  ADD KEY `goma_reves_id` (`goma_reves_id`),
  ADD KEY `madero_id` (`madero_id`);

--
-- Indices de la tabla `carrito_control`
--
ALTER TABLE `carrito_control`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `carrito_producto`
--
ALTER TABLE `carrito_producto`
  ADD PRIMARY KEY (`producto_id`);

--
-- Indices de la tabla `marca`
--
ALTER TABLE `marca`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `nombre` (`nombre`);

--
-- Indices de la tabla `producto`
--
ALTER TABLE `producto`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `sku` (`sku`),
  ADD KEY `marca_id` (`marca_id`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `carrito_armado`
--
ALTER TABLE `carrito_armado`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `marca`
--
ALTER TABLE `marca`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `producto`
--
ALTER TABLE `producto`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `carrito_armado`
--
ALTER TABLE `carrito_armado`
  ADD CONSTRAINT `carrito_armado_ibfk_1` FOREIGN KEY (`goma_derecha_id`) REFERENCES `producto` (`id`),
  ADD CONSTRAINT `carrito_armado_ibfk_2` FOREIGN KEY (`goma_reves_id`) REFERENCES `producto` (`id`),
  ADD CONSTRAINT `carrito_armado_ibfk_3` FOREIGN KEY (`madero_id`) REFERENCES `producto` (`id`);

--
-- Filtros para la tabla `carrito_producto`
--
ALTER TABLE `carrito_producto`
  ADD CONSTRAINT `carrito_producto_ibfk_1` FOREIGN KEY (`producto_id`) REFERENCES `producto` (`id`);

--
-- Filtros para la tabla `producto`
--
ALTER TABLE `producto`
  ADD CONSTRAINT `producto_ibfk_1` FOREIGN KEY (`marca_id`) REFERENCES `marca` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
