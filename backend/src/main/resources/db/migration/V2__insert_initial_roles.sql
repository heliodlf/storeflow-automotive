INSERT INTO roles (name, description)
VALUES
    ('ADMIN', 'Administrador do sistema'),
    ('GERENTE', 'Gerenciamento da operação'),
    ('VENDEDOR', 'Vendas, clientes e orçamentos'),
    ('OPERACIONAL', 'Execução e acompanhamento dos serviços')
ON CONFLICT (name) DO NOTHING;