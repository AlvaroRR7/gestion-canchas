-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 15-12-2026 a las 23:07:51
-- Versión del servidor: 10.11.19-MariaDB
-- Versión de PHP: 8.5.13

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `complejo_futbol`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `cancha_baby`
--

CREATE TABLE `cancha_baby` (
  `reserva_id` int(11) NOT NULL,
  `incluye_balon_peto` tinyint(1) NOT NULL,
  `cantidad_jugadores` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `cancha_baby`
--

INSERT INTO `cancha_baby` (`reserva_id`, `incluye_balon_peto`, `cantidad_jugadores`) VALUES
(1, 1, 10);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `cancha_futbolito`
--

CREATE TABLE `cancha_futbolito` (
  `reserva_id` int(11) NOT NULL,
  `con_iluminacion` tinyint(1) NOT NULL,
  `tipo_pasto` varchar(30) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `cancha_futbolito`
--

INSERT INTO `cancha_futbolito` (`reserva_id`, `con_iluminacion`, `tipo_pasto`) VALUES
(2, 1, '2222'),
(3, 1, 'aaaaaa');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `cliente`
--

CREATE TABLE `cliente` (
  `rut` varchar(12) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `telefono` varchar(15) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `cliente`
--

INSERT INTO `cliente` (`rut`, `nombre`, `telefono`) VALUES
('2222222222', '222', 'aaaaaa'),
('22578447-7', 'alvaro ramirez', '56920324468'),
('33578447-9', 'aaaaaaaaaaa', '12345678');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `reserva_cancha`
--

CREATE TABLE `reserva_cancha` (
  `id` int(11) NOT NULL,
  `codigo_reserva` varchar(20) NOT NULL,
  `horas_arriendo` int(11) NOT NULL,
  `estado` varchar(20) NOT NULL,
  `cliente_rut` varchar(12) NOT NULL,
  `tipo_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `reserva_cancha`
--

INSERT INTO `reserva_cancha` (`id`, `codigo_reserva`, `horas_arriendo`, `estado`, `cliente_rut`, `tipo_id`) VALUES
(1, 'res-01', 4, 'Pagada', '22578447-7', 2),
(2, 'erfdcc', 4, 'Cancelada', '2222222222', 1),
(3, 'aaaaaaaaaaaa', 12, 'Pagada', '33578447-9', 1);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `tipo_cancha`
--

CREATE TABLE `tipo_cancha` (
  `id` int(11) NOT NULL,
  `nombre` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `tipo_cancha`
--

INSERT INTO `tipo_cancha` (`id`, `nombre`) VALUES
(2, 'Cancha Baby Futbol'),
(1, 'Cancha Futbolito');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `cancha_baby`
--
ALTER TABLE `cancha_baby`
  ADD PRIMARY KEY (`reserva_id`);

--
-- Indices de la tabla `cancha_futbolito`
--
ALTER TABLE `cancha_futbolito`
  ADD PRIMARY KEY (`reserva_id`);

--
-- Indices de la tabla `cliente`
--
ALTER TABLE `cliente`
  ADD PRIMARY KEY (`rut`);

--
-- Indices de la tabla `reserva_cancha`
--
ALTER TABLE `reserva_cancha`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `codigo_reserva` (`codigo_reserva`),
  ADD KEY `cliente_rut` (`cliente_rut`),
  ADD KEY `tipo_id` (`tipo_id`);

--
-- Indices de la tabla `tipo_cancha`
--
ALTER TABLE `tipo_cancha`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `nombre` (`nombre`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `reserva_cancha`
--
ALTER TABLE `reserva_cancha`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT de la tabla `tipo_cancha`
--
ALTER TABLE `tipo_cancha`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `cancha_baby`
--
ALTER TABLE `cancha_baby`
  ADD CONSTRAINT `cancha_baby_ibfk_1` FOREIGN KEY (`reserva_id`) REFERENCES `reserva_cancha` (`id`) ON DELETE CASCADE;

--
-- Filtros para la tabla `cancha_futbolito`
--
ALTER TABLE `cancha_futbolito`
  ADD CONSTRAINT `cancha_futbolito_ibfk_1` FOREIGN KEY (`reserva_id`) REFERENCES `reserva_cancha` (`id`) ON DELETE CASCADE;

--
-- Filtros para la tabla `reserva_cancha`
--
ALTER TABLE `reserva_cancha`
  ADD CONSTRAINT `reserva_cancha_ibfk_1` FOREIGN KEY (`cliente_rut`) REFERENCES `cliente` (`rut`),
  ADD CONSTRAINT `reserva_cancha_ibfk_2` FOREIGN KEY (`tipo_id`) REFERENCES `tipo_cancha` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
