CREATE TABLE IF NOT EXISTS requisicao (
	id VARCHAR(255) PRIMARY KEY,
	hospital_id VARCHAR(255) NOT NULL,
	tempo_atendimento BIGINT NOT NULL,
	data_hora TIMESTAMP NOT NULL,
	tipo_sanguineo VARCHAR(10) NOT NULL,
	quantidade INT NOT NULL,
	status VARCHAR(30) NOT NULL
);