# Política de privacidade — BoothTally

**Data de vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh)  
**Contato:** maanindersinghsidhu@gmail.com  
**Endorço:** 89 Queens Head Road, Birmingham, Reino Unido

## 1. Prioridade offline e sem contas obrigatórias
O BoothTally funciona 100% offline para registrar vendas de mercado, inventário de SKU, taxas de barraca e exportações CSV. Você nunca é obrigado a criar uma conta ou fazer login para usar o aplicativo principal.

## 2. Dados armazenados localmente no seu dispositivo
Eventos de mercado, preços de SKU, custos, contagens de estoque e registros de vendas são armazenados localmente em um banco de dados Room criptografado em repouso e preferências DataStore no seu dispositivo.

## 3. Sincronização em nuvem opcional e consultoria de IA (Pro)
- **Login opcional com Google e sincronização no Cloud Firestore**: Ativado apenas se você fizer login explicitamente com Google nas Configurações. Os registros sincronizados ficam no Cloud Firestore sob seu ID de usuário autenticado (`/users/{uid}/...`).
- **Consultor Gemini**: Envia apenas métricas anônimas de desempenho de SKU e uma foto opcional da mesa escolhida pelo seletor de fotos nativo sem permissões especiais ao tocar em "Analisar desempenho no mercado".
- **Google Play Billing**: Assinaturas e compras vitalícias são processadas com segurança pelo Google Play. O BoothTally nunca vê ou armazena os dados do seu cartão de pagamento.

## 4. Permissões e anúncios
O BoothTally contém **zero anúncios**, **zero rastreadores de terceiros** e solicita **zero permissões de execução invasivas** (sem acesso a câmera, contatos ou localização).

## 5. Exclusão e contato
Você pode sair da conta, excluir dados locais limpando o armazenamento do aplicativo ou solicitar a exclusão de registros sincronizados na nuvem a qualquer momento enviando um e-mail para `maanindersinghsidhu@gmail.com`.
