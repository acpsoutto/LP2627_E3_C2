package com.upt.lp.objetosperdidos.service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.validator.routines.EmailValidator;
import org.mindrot.jbcrypt.BCrypt;          // ou org.springframework.security.crypto.bcrypt.BCrypt
import org.passay.CharacterRule;
import org.passay.EnglishCharacterData;
import org.passay.PasswordData;
import org.passay.PasswordValidator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.upt.lp.objetosperdidos.dto.UtilizadorDadosDTO;
import com.upt.lp.objetosperdidos.entity.TipoUtilizador;
import com.upt.lp.objetosperdidos.entity.Utilizador;
import com.upt.lp.objetosperdidos.repository.UtilizadorRepository;

import jakarta.annotation.PostConstruct;

/**
 * Serviço com a lógica de negócio relativa aos utilizadores: registo,
 * autenticação, atualização de dados pessoais e gestão de tipos de conta.
 * <p>
 * Os erros de negócio são sinalizados com (ResponseStatusException),
 * que o Spring converte diretamente no código HTTP correspondente.
 */
@Service
public class UtilizadorService {
    /** Email da conta de gestor criada por omissão no arranque da aplicação. */
    private static final String GESTOR_EMAIL = "gestor@upt.pt";
    /** Password inicial da conta de gestor criada por omissão. */
    private static final String GESTOR_PASSWORD = "Gestor@123";
    /** Repositório de acesso aos dados dos utilizadores. */
    private final UtilizadorRepository utilizadorRepository;
    /**
     * Contador de tentativas de login falhadas, por email.
     * <p>
     * Guardado apenas em memória: é perdido quando a aplicação reinicia e não
     * é partilhado entre várias instâncias.
     */
    private final Map<String, Integer> tentativasPorEmail = new ConcurrentHashMap<>();

    /** Validador de passwords: exige pelo menos 1 maiúscula e 1 carácter especial. */
    private final PasswordValidator validadorPassword = new PasswordValidator(
            new CharacterRule(EnglishCharacterData.UpperCase, 1),
            new CharacterRule(EnglishCharacterData.Special, 1)
    );
    /** Validador do formato dos endereços de email. */
    private final EmailValidator validadorEmail = EmailValidator.getInstance();

    /**
     * Construtor.
     *
     * @param utilizadorRepository repositório de utilizadores
     */
    public UtilizadorService(UtilizadorRepository utilizadorRepository) {
        this.utilizadorRepository = utilizadorRepository;
    }

    /**
     * Cria a conta de gestor por omissão, caso ainda não exista.
     * <p>
     * Executado automaticamente após a construção do serviço. A password inicial
     * é guardada encriptada com BCrypt.
     */
    @PostConstruct
    public void criarGestorSeNaoExistir() {
        if (!utilizadorRepository.existsByEmail(GESTOR_EMAIL)) {
            Utilizador gestor = new Utilizador("Gestor", GESTOR_EMAIL, gerarHash(GESTOR_PASSWORD), TipoUtilizador.GESTOR);
            utilizadorRepository.save(gestor);
        }
    }
    
    /**
     * Devolve todos os utilizadores registados.
     *
     * @return lista de utilizadores (vazia se não existirem)
     */
    @Transactional(readOnly = true)
    public List<Utilizador> getAllUtilizadores() {
        return utilizadorRepository.findAll();
    }

    /**
     * Procura um utilizador pelo identificador.
     *
     * @param id identificador do utilizador
     * @return o utilizador encontrado
     * @throws ResponseStatusException com estado 404 se não existir nenhum
     *                                 utilizador com esse ID
     */
    @Transactional(readOnly = true)
    public Utilizador getUtilizador(Integer id) {
        return utilizadorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado"));
    }
    
    /**
     * Regista um novo utilizador com conta do tipo (TipoUtilizador#NORMAL).
     * <p>
     * O nome e o email são aparados (trim) antes de serem validados e guardados.
     * O tipo de conta é sempre definido pelo serviço, nunca pelo cliente, e a
     * password é guardada encriptada com BCrypt.
     *
     * @param dados dados de registo (nome, email e password, todos obrigatórios)
     * @return o utilizador criado e persistido
     * @throws ResponseStatusException com estado 400 se faltar algum campo, se o nome
     *                                 tiver mais de 100 caracteres, se o email for
     *                                 inválido ou se a password não cumprir as regras
     * @throws ResponseStatusException com estado 409 se o email já estiver registado
     */
    @Transactional
    public Utilizador registrar(UtilizadorDadosDTO dados) {
        if (dados.nome() == null || dados.nome().isBlank()
                || dados.email() == null || dados.email().isBlank()
                || dados.password() == null || dados.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome, email e password são obrigatórios.");
        }

        String nome = dados.nome().trim();
        String email = dados.email().trim();

        if (nome.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome demasiado longo.");
        }
        if (!emailValido(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formato de email inválido.");
        }
        if (!passwordValida(dados.password())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A password deve ter pelo menos uma maiúscula e um carácter especial.");
        }
        if (utilizadorRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email já registado.");
        }

        Utilizador novo = new Utilizador(
                nome,
                email,
                gerarHash(dados.password()),
                TipoUtilizador.NORMAL   // o tipo é sempre definido aqui, nunca pelo cliente
        );
        return utilizadorRepository.save(novo);
    }

    /**
     * Autentica um utilizador através do email e da password.
     * <p>
     * Cada falha de credenciais (email inexistente ou password errada) incrementa
     * um contador em memória associado ao email. À terceira falha consecutiva a
     * resposta passa a indicar "Três tentativas falhadas" e o contador é reposto
     * a zero; num login bem-sucedido o contador é removido.
     * <p>
     * A verificação do estado banido é feita só depois de a password ser validada.
     *
     * @param email    email do utilizador
     * @param password password em texto simples
     * @return o utilizador autenticado
     * @throws ResponseStatusException com estado 400 se o email ou a password
     *                                 estiverem em falta
     * @throws ResponseStatusException com estado 401 se as credenciais forem inválidas
     * @throws ResponseStatusException com estado 403 se a conta estiver banida
     */
    public Utilizador autenticar(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email e password são obrigatórios.");
        }

        String emailLimpo = email.trim();

        Utilizador u = utilizadorRepository.findByEmail(emailLimpo).orElse(null);
        if (u == null || !BCrypt.checkpw(password, u.getPassword())) {
            int tentativas = tentativasPorEmail.getOrDefault(emailLimpo, 0) + 1;
            if (tentativas >= 3) {
                tentativasPorEmail.put(emailLimpo, 0);
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Três tentativas falhadas.");
            }
            tentativasPorEmail.put(emailLimpo, tentativas);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas.");
        }

        if (u.getTipo() == TipoUtilizador.BANIDO) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado. Esta conta encontra-se banida.");
        }

        tentativasPorEmail.remove(emailLimpo);
        return u;
    }

    /**
     * Atualiza os dados pessoais de um utilizador ativo.
     * <p>
     * Todas as validações são feitas antes de qualquer alteração. Só são
     * alterados os campos preenchidos (não nulos nem vazios); nome e email são
     * aparados e a nova password é guardada encriptada com BCrypt.
     *
     * @param id    identificador do utilizador a atualizar
     * @param dados novos dados (campos não preenchidos são ignorados)
     * @return o utilizador atualizado e persistido
     * @throws ResponseStatusException com estado 400 se o nome for demasiado longo,
     *                                 o email tiver formato inválido ou a password
     *                                 não cumprir as regras
     * @throws ResponseStatusException com estado 403 se o utilizador estiver banido
     * @throws ResponseStatusException com estado 404 se o utilizador não existir
     * @throws ResponseStatusException com estado 409 se o novo email já pertencer
     *                                 a outro utilizador
     */
    @Transactional
    public Utilizador atualizarDadosPessoais(Integer id, UtilizadorDadosDTO dados) {        
    	Utilizador existente = getAtivo(id);

        String novoNome = dados.nome() != null ? dados.nome().trim() : null;
        String novoEmail = dados.email() != null ? dados.email().trim() : null;
        String novaPassword = dados.password();

        // 1. Validar tudo primeiro
        if (novoNome != null && novoNome.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome demasiado longo (máx. 100 caracteres).");
        }

        if (novoEmail != null && !novoEmail.isEmpty()) {
            if (!emailValido(novoEmail)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formato de email inválido.");
            }
            Utilizador outro = utilizadorRepository.findByEmail(novoEmail).orElse(null);
            if (outro != null && outro.getIdUtilizador() != id.intValue()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "O novo email já existe no sistema.");
            }
        }

        if (novaPassword != null && !novaPassword.isBlank() && !passwordValida(novaPassword)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A nova password deve conter uma maiúscula e um carácter especial.");
        }

        // 2. Aplicar alterações
        if (novoNome != null && !novoNome.isEmpty()) {
            existente.setNome(novoNome);
        }
        if (novoEmail != null && !novoEmail.isEmpty()) {
            existente.setEmail(novoEmail);
        }
        if (novaPassword != null && !novaPassword.isBlank()) {
            existente.setPassword(gerarHash(novaPassword));
        }

        return utilizadorRepository.save(existente);
    }

    /**
     * Verifica se um email é válido: não nulo, com no máximo 100 caracteres
     * (limite da coluna na base de dados) e com formato correto.
     *
     * @param email email a validar
     * @return (true) se o email for válido, (false) caso contrário
     */
    private boolean emailValido(String email) {
        return email != null && email.length() <= 100 && validadorEmail.isValid(email);
    }

    /**
     * Verifica se uma password cumpre as regras de complexidade
     * (pelo menos 1 maiúscula e 1 carácter especial).
     *
     * @param password password em texto simples
     * @return (true) se a password for válida, (false) caso contrário
     */
    private boolean passwordValida(String password) {
        return validadorPassword.validate(new PasswordData(password)).isValid();
    }

    /**
     * Gera o hash BCrypt de uma password, com um salt aleatório.
     *
     * @param password password em texto simples
     * @return hash BCrypt a guardar na base de dados
     */
    private String gerarHash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }
    
    /**
     * Devolve um utilizador, garantindo que não está banido.
     *
     * @param id identificador do utilizador
     * @return o utilizador, se existir e não estiver banido
     * @throws ResponseStatusException com estado 404 se o utilizador não existir
     * @throws ResponseStatusException com estado 403 se o utilizador estiver banido
     */
    public Utilizador getAtivo(Integer id) {
        Utilizador u = getUtilizador(id);
        if (u.getTipo() == TipoUtilizador.BANIDO) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Utilizador banido.");
        }
        return u;
    }
    
    /**
     * Garante que o utilizador indicado é um gestor.
     *
     * @param id identificador do utilizador a verificar
     * @return o utilizador, se for do tipo (TipoUtilizador#GESTOR)
     * @throws ResponseStatusException com estado 404 se o utilizador não existir
     * @throws ResponseStatusException com estado 403 se o utilizador não for gestor
     */
    public Utilizador exigirGestor(Integer id) {
        Utilizador u = getUtilizador(id);
        if (u.getTipo() != TipoUtilizador.GESTOR) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Apenas gestores podem aceder a esta operação.");
        }
        return u;
    }
    /**
     * Altera o tipo de conta de um utilizador (por exemplo, para o banir).
     * <p>
     * Só um gestor pode executar esta operação.
     *
     * @param idGestor identificador do gestor que realiza a operação
     * @param idAlvo   identificador do utilizador cujo tipo vai ser alterado
     * @param novoTipo novo tipo de conta
     * @return o utilizador alvo, já atualizado e persistido
     * @throws ResponseStatusException com estado 404 se o gestor ou o utilizador
     *                                 alvo não existirem
     * @throws ResponseStatusException com estado 403 se {@code idGestor} não
     *                                 corresponder a um gestor
     */
    public Utilizador alterarTipo(Integer idGestor, Integer idAlvo, TipoUtilizador novoTipo) {
    	exigirGestor(idGestor);
        Utilizador alvo = getUtilizador(idAlvo);
        alvo.setTipo(novoTipo);
        return utilizadorRepository.save(alvo);
    }
}