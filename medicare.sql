-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Tempo de geração: 23/08/2026 às 02:01
-- Versão do servidor: 10.4.27-MariaDB
-- Versão do PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Banco de dados: `medicare`
--

-- --------------------------------------------------------

--
-- Estrutura para tabela `consultas`
--

CREATE TABLE `consultas` (
  `id` bigint(20) NOT NULL,
  `paciente_id` bigint(20) NOT NULL,
  `medico_id` bigint(20) NOT NULL,
  `data_hora` datetime NOT NULL,
  `motivo` varchar(50) DEFAULT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'AGENDADO',
  `observacoes` text DEFAULT NULL,
  `convenio` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `consultas`
--

INSERT INTO `consultas` (`id`, `paciente_id`, `medico_id`, `data_hora`, `motivo`, `status`, `observacoes`, `convenio`) VALUES
(1, 1, 1, '2026-08-22 11:00:00', 'Retorno', 'FINALIZADO', 'Alergia a dipirona', NULL),
(2, 2, 2, '2026-08-22 11:30:00', 'Rotina', 'FINALIZADO', 'Paciente preferiu aguardar na recepção', NULL),
(3, 3, 1, '2026-08-22 14:30:00', 'Primeira Consulta', 'AGENDADO', NULL, NULL),
(4, 2, 2, '2026-08-22 10:00:00', 'Rotina', 'AGENDADO', 'Checkup anual infantil', 'Amil'),
(5, 3, 1, '2026-08-22 09:30:00', 'Retorno', 'FINALIZADO', 'Apresentar exames de sangue', 'Particular'),
(6, 7, 3, '2026-08-22 11:00:00', 'Primeira Consulta', 'CANCELADO', 'Paciente ligou para cancelar por imprevisto', 'Particular'),
(7, 10, 4, '2026-08-22 14:00:00', 'Rotina', 'FINALIZADO', 'Avaliação de pintas na pele', 'Particular'),
(8, 8, 2, '2026-08-22 15:30:00', 'Primeira Consulta', 'AGENDADO', 'Tosse seca e febre leve', 'Amil'),
(9, 5, 4, '2026-08-22 16:00:00', 'Retorno', 'AGENDADO', 'Retorno tratamento acne', 'Unimed'),
(10, 9, 3, '2026-08-23 09:00:00', 'Primeira Consulta', 'AGENDADO', 'Dor lombar aguda', 'NotreDame Intermédica'),
(11, 1, 1, '2026-08-22 11:30:00', 'Primeira Consulta', 'AGENDADO', '', NULL),
(12, 5, 2, '2026-08-22 12:30:00', 'Retorno', 'AGENDADO', '', NULL),
(13, 7, 2, '2026-08-22 19:00:00', 'Primeira Consulta', 'AGENDADO', '', NULL),
(14, 4, 2, '2026-08-23 18:30:00', 'Primeira Consulta', 'AGENDADO', '', NULL),
(15, 4, 2, '2026-08-22 18:30:00', 'Primeira Consulta', 'AGENDADO', '', NULL);

-- --------------------------------------------------------

--
-- Estrutura para tabela `convenios`
--

CREATE TABLE `convenios` (
  `id` bigint(20) NOT NULL,
  `nome` varchar(100) NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'ATIVO'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `convenios`
--

INSERT INTO `convenios` (`id`, `nome`, `status`) VALUES
(1, 'Amil', 'ATIVO'),
(2, 'Unimed', 'ATIVO'),
(3, 'Bradesco Saúde', 'ATIVO'),
(4, 'Particular', 'ATIVO'),
(5, 'SulAmérica', 'ATIVO'),
(6, 'NotreDame Intermédica', 'ATIVO'),
(7, 'Prevent Senior', 'ATIVO'),
(8, 'Porto Seguro Saúde', 'ATIVO'),
(9, 'Golden Cross', 'ATIVO');

-- --------------------------------------------------------

--
-- Estrutura para tabela `especialidades`
--

CREATE TABLE `especialidades` (
  `id` bigint(20) NOT NULL,
  `nome` varchar(100) NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'ATIVO'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `especialidades`
--

INSERT INTO `especialidades` (`id`, `nome`, `status`) VALUES
(2, 'Pedatria', 'ATIVO'),
(3, 'Gastroentenreologista', 'ATIVO'),
(5, 'Clínica Geral', 'ATIVO'),
(6, 'Dermatologia', 'ATIVO'),
(7, 'Pediatria', 'ATIVO'),
(8, 'Ortopedia', 'ATIVO'),
(9, 'Ginecologia', 'ATIVO'),
(10, 'Oftalmologia', 'ATIVO'),
(11, 'Neurologia', 'ATIVO'),
(12, 'Psiquiatria', 'ATIVO'),
(13, 'Nutrição', 'ATIVO'),
(45, 'Cardiologia', 'ATIVO');

-- --------------------------------------------------------

--
-- Estrutura para tabela `medicos`
--

CREATE TABLE `medicos` (
  `id` bigint(20) NOT NULL,
  `usuario_id` bigint(20) NOT NULL,
  `crm` varchar(20) NOT NULL,
  `especialidade` varchar(100) NOT NULL,
  `telefone` varchar(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `medicos`
--

INSERT INTO `medicos` (`id`, `usuario_id`, `crm`, `especialidade`, `telefone`) VALUES
(1, 3, 'CRM-DF 12345', 'Cardiologia', '11987535080'),
(2, 4, 'CRM-DF 67890', 'Pediatria', '61981894456'),
(3, 5, '111111', 'Ortopedia', '(11) 97777-3333'),
(4, 6, '222222', 'Dermatologia', '(11) 96666-4444'),
(5, 9, 'teste', 'teste', '61985665544');

-- --------------------------------------------------------

--
-- Estrutura para tabela `pacientes`
--

CREATE TABLE `pacientes` (
  `id` bigint(20) NOT NULL,
  `nome` varchar(100) NOT NULL,
  `cpf` varchar(14) NOT NULL,
  `data_nascimento` date DEFAULT NULL,
  `telefone` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `convenio` varchar(100) DEFAULT NULL,
  `carteirinha` varchar(50) DEFAULT NULL,
  `validade_carteirinha` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `pacientes`
--

INSERT INTO `pacientes` (`id`, `nome`, `cpf`, `data_nascimento`, `telefone`, `email`, `convenio`, `carteirinha`, `validade_carteirinha`) VALUES
(1, 'Carlos Mendes', '111.222.333-44', '1984-05-20', '(61) 98881-4440', 'carlos@gmail.com', 'Particular', NULL, NULL),
(2, 'Marina Souza', '555.666.777-88', '1992-10-15', '(61) 99999-5555', 'marina@gmail.com', 'Unimed', '123456789', '2027-12-31'),
(3, 'João Ribeiro', '999.888.777-66', '1975-03-10', '(61) 97777-3333', 'joao@yahoo.com', 'Amil', '987654321', '2026-10-10'),
(4, 'Tatiana Silva', '010.046.911-65', '1986-07-29', '(61) 98232-9638', 'thatyanna23@gmail.com', 'Bradesco Saúde', '1020304050', '2037-02-01'),
(5, 'Lucas Martins', '555.555.555-55', '2005-09-05', '(11) 93333-7777', 'lucas@email.com', 'Unimed', 'UNI-654321', NULL),
(6, 'Beatriz Souza', '666.666.666-66', '1980-12-01', '(11) 92222-8888', 'beatriz@email.com', 'SulAmérica', 'SUL-998877', NULL),
(7, 'Carlos Eduardo', '777.777.777-77', '1960-03-14', '(11) 91111-9999', 'carlos@email.com', 'Particular', NULL, NULL),
(8, 'Amanda Dias', '888.888.888-88', '2010-06-25', '(11) 90000-0000', 'amanda@email.com', 'Amil', 'AMI-554433', NULL),
(9, 'Felipe Castro', '999.999.999-99', '1992-11-30', '(11) 91234-5678', 'felipe@email.com', 'NotreDame Intermédica', 'NOT-332211', NULL),
(10, 'Julia Santos', '000.000.000-00', '1988-08-22', '(11) 98765-4321', 'julia@email.com', 'Particular', NULL, NULL);

-- --------------------------------------------------------

--
-- Estrutura para tabela `pagamentos`
--

CREATE TABLE `pagamentos` (
  `id` bigint(20) NOT NULL,
  `consulta_id` bigint(20) NOT NULL,
  `valor_previsto` decimal(10,2) NOT NULL,
  `valor_recebido` decimal(10,2) DEFAULT NULL,
  `forma_pagamento` varchar(50) DEFAULT NULL,
  `observacao` text DEFAULT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'PENDENTE',
  `data_pagamento` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `pagamentos`
--

INSERT INTO `pagamentos` (`id`, `consulta_id`, `valor_previsto`, `valor_recebido`, `forma_pagamento`, `observacao`, `status`, `data_pagamento`) VALUES
(1, 1, 0.00, 0.00, 'CONVENIO', 'Faturado via Bradesco Saúde', 'PAGO', '2026-08-21 08:50:00'),
(2, 2, 0.00, 0.00, 'CONVENIO', 'Faturado via SulAmérica', 'PAGO', '2026-08-21 14:15:00'),
(3, 5, 250.00, 250.00, 'PIX', 'Pagamento recebido na recepção', 'PAGO', '2026-08-22 09:20:00'),
(4, 7, 300.00, 300.00, 'CARTAO_CREDITO', 'Consulta dermatológica particular', 'PAGO', '2026-08-22 13:50:00');

-- --------------------------------------------------------

--
-- Estrutura para tabela `prontuarios`
--

CREATE TABLE `prontuarios` (
  `id` bigint(20) NOT NULL,
  `consulta_id` bigint(20) NOT NULL,
  `queixa_principal` text DEFAULT NULL,
  `anamnese` text DEFAULT NULL,
  `prescricao` text DEFAULT NULL,
  `diagnostico` text DEFAULT NULL,
  `data_retorno_sugerido` date DEFAULT NULL,
  `atestado` text DEFAULT NULL,
  `laudo` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `prontuarios`
--

INSERT INTO `prontuarios` (`id`, `consulta_id`, `queixa_principal`, `anamnese`, `prescricao`, `diagnostico`, `data_retorno_sugerido`, `atestado`, `laudo`) VALUES
(1, 1, 'Coração acelerado e falta de ar', 'Paciente relata episódios noturnos de taquicardia há 2 semanas.', 'Solicitado Holter 24h e Ecocardiograma. Prescrito Atenolol 25mg.', 'Arritmia a esclarecer', '2026-09-06', NULL, NULL),
(2, 2, 'Paciente se queixa de muita dor de cabeça', 'Sem causa diagnosticada', 'Ibuprofeno de 3 em 3 horas', 'CID-710820', '2026-08-26', 'Atesto para devidos fins que o paciente deve ficar 3 dias afastados de suas atividades laborarais.', NULL),
(4, 7, 'Dor de garganta, coriza e febre baixa há dois dias.', 'Paciente relata início dos sintomas há dois dias, sem falta de ar ou outras complicações. Nega alergias medicamentosas e doenças crônicas.', 'Paracetamol 500 mg: tomar 1 comprimido a cada 6 horas, em caso de dor ou febre, por até 3 dias. Manter hidratação e repouso.', 'CidInfecção aguda das vias aéreas superiores (resfriado comum).', NULL, 'Paciente necessita permanecer afastado de suas atividades por 1 dia, a partir da data deste atendimento.', 'Paciente apresenta quadro clínico compatível com infecção viral leve das vias aéreas superiores, sem sinais de gravidade no momento.');

-- --------------------------------------------------------

--
-- Estrutura para tabela `usuarios`
--

CREATE TABLE `usuarios` (
  `id` bigint(20) NOT NULL,
  `nome` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `senha` varchar(255) NOT NULL,
  `perfil` varchar(50) NOT NULL,
  `status` varchar(20) DEFAULT 'ATIVO'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `usuarios`
--

INSERT INTO `usuarios` (`id`, `nome`, `email`, `senha`, `perfil`, `status`) VALUES
(1, 'Ana Souza', 'admin@medicare.com.br', '123456', 'ADMINISTRADOR', 'ATIVO'),
(2, 'Juliana Lima', 'recepcao@medicare.com.br', '123456', 'RECEPCAO', 'ATIVO'),
(3, 'Dr. Marcos Silva', 'medico@medicare.com.br', '123456', 'MEDICO', 'ATIVO'),
(4, 'Dra. Beatriz Nunes', 'beatriz@medicare.com.br', '123456', 'MEDICO', 'ATIVO'),
(5, 'Márcio Pereira da silva', 'marcio@medicare.com.br', '99677936', 'ADMINISTRADOR', 'ATIVO'),
(6, 'João Guilherme', 'joao@medicare.com.br', '3214/DF', 'MEDICO', 'ATIVO'),
(7, 'Mariana Costa (Recepção)', 'mariana@medicare.com.br', 'recepcao123', 'RECEPCAO', 'ATIVO'),
(8, 'teste', 'teste@medicare.com.br', '123456', 'RECEPCAO', 'ATIVO'),
(9, 'teste da silva', 'teste@teste.com.br', 'teste', 'MEDICO', 'ATIVO');

--
-- Índices para tabelas despejadas
--

--
-- Índices de tabela `consultas`
--
ALTER TABLE `consultas`
  ADD PRIMARY KEY (`id`),
  ADD KEY `paciente_id` (`paciente_id`),
  ADD KEY `medico_id` (`medico_id`);

--
-- Índices de tabela `convenios`
--
ALTER TABLE `convenios`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_nome_convenio` (`nome`);

--
-- Índices de tabela `especialidades`
--
ALTER TABLE `especialidades`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_nome_especialidade` (`nome`);

--
-- Índices de tabela `medicos`
--
ALTER TABLE `medicos`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `usuario_id` (`usuario_id`),
  ADD UNIQUE KEY `crm` (`crm`);

--
-- Índices de tabela `pacientes`
--
ALTER TABLE `pacientes`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `cpf` (`cpf`);

--
-- Índices de tabela `pagamentos`
--
ALTER TABLE `pagamentos`
  ADD PRIMARY KEY (`id`),
  ADD KEY `IDX_pagamentos_consulta` (`consulta_id`);

--
-- Índices de tabela `prontuarios`
--
ALTER TABLE `prontuarios`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_prontuario_consulta` (`consulta_id`);

--
-- Índices de tabela `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT para tabelas despejadas
--

--
-- AUTO_INCREMENT de tabela `consultas`
--
ALTER TABLE `consultas`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=16;

--
-- AUTO_INCREMENT de tabela `convenios`
--
ALTER TABLE `convenios`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=41;

--
-- AUTO_INCREMENT de tabela `especialidades`
--
ALTER TABLE `especialidades`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=46;

--
-- AUTO_INCREMENT de tabela `medicos`
--
ALTER TABLE `medicos`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT de tabela `pacientes`
--
ALTER TABLE `pacientes`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT de tabela `pagamentos`
--
ALTER TABLE `pagamentos`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT de tabela `prontuarios`
--
ALTER TABLE `prontuarios`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT de tabela `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- Restrições para tabelas despejadas
--

--
-- Restrições para tabelas `consultas`
--
ALTER TABLE `consultas`
  ADD CONSTRAINT `consultas_ibfk_1` FOREIGN KEY (`paciente_id`) REFERENCES `pacientes` (`id`),
  ADD CONSTRAINT `consultas_ibfk_2` FOREIGN KEY (`medico_id`) REFERENCES `medicos` (`id`);

--
-- Restrições para tabelas `medicos`
--
ALTER TABLE `medicos`
  ADD CONSTRAINT `medicos_ibfk_1` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`) ON DELETE CASCADE;

--
-- Restrições para tabelas `pagamentos`
--
ALTER TABLE `pagamentos`
  ADD CONSTRAINT `FK_pagamentos_consulta` FOREIGN KEY (`consulta_id`) REFERENCES `consultas` (`id`) ON DELETE CASCADE;

--
-- Restrições para tabelas `prontuarios`
--
ALTER TABLE `prontuarios`
  ADD CONSTRAINT `FK_prontuario_consulta` FOREIGN KEY (`consulta_id`) REFERENCES `consultas` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
