package com.example.reciclismoedy;

import android.Manifest;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * ARQUIVO ÚNICO: RECICLISMO APP ADAPTADO PARA API 23+ (10 TELAS INTEGRADAS)
 * Gerenciamento de estado de telas dinâmico, banco de dados SQLite nativo,
 * permissões em tempo de execução e navegação centralizada por Dispatcher.
 */
public class MainActivity extends AppCompatActivity {

    // Gerenciador de Banco de Dados e Adaptador
    private BancoDados db;
    private BikeAdapter adapter;
    private ListView listViewBikes;

    // Declaração dos Containers das 10 Telas do Projeto
    private View tela1Principal;
    private View tela2CadastroBike;
    private View tela3Login;
    private View tela4CadastroUsuario;
    private View tela5Dashboard;
    private View tela6Oficina;
    private View tela7Distribuicao;
    private View tela8Sobre;
    private View tela9Faq;
    private View tela10Configuracoes;

    // Elementos de captura de mídia (Tela 2)
    private ImageView imgPreview;
    private EditText editDescricao;
    private String caminhoFotoSalva = "";

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = new BancoDados(this);

        // Inicialização de todas as 10 telas via código
        inicializarTodasAsTelas();

        // Define a Tela de Login (Tela 3) como o ponto de partida do App
        setContentView(tela3Login);

        // Sistema central de retorno físico/gestos compatível com API 23+ e AndroidX
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Se estiver em qualquer sub-tela, o botão voltar retorna ao Dashboard ou Login de forma segura
                if (tela3Login.isShown()) {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                } else if (tela5Dashboard.isShown()) {
                    setContentView(tela3Login);
                } else {
                    setContentView(tela5Dashboard);
                }
            }
        });
    }

    private void inicializarTodasAsTelas() {
        criarTela1Principal();
        criarTela2CadastroBike();
        criarTela3Login();
        criarTela4CadastroUsuario();
        criarTela5Dashboard();
        criarTela6Oficina();
        criarTela7Distribuicao();
        criarTela8Sobre();
        criarTela9Faq();
        criarTela10Configuracoes();
    }

    // Métodos utilitários para estilização padrão de botões e textos nas telas estruturadas
    private Button criarBotaoMenu(String texto, int corHex, View.OnClickListener clique) {
        Button btn = new Button(this);
        btn.setText(texto);
        btn.setTextColor(Color.WHITE);
        btn.setBackgroundColor(corHex);
        btn.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 8, 0, 8);
        btn.setLayoutParams(params);
        btn.setOnClickListener(clique);
        return btn;
    }

    private void adicionarTituloTela(LinearLayout container, String texto) {
        TextView tv = new TextView(this);
        tv.setText(texto);
        tv.setTextSize(22);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setTextColor(Color.parseColor("#2E7D32"));
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(0, 16, 0, 24);
        container.addView(tv);
    }

    // =========================================================================
    // CONSTRUÇÃO DAS 10 TELAS PROGRAMÁTICAS
    // =========================================================================

    // TELA 1: Feed Principal (Listagem das Bicicletas Doadas)
    private void criarTela1Principal() {
        RelativeLayout root = new RelativeLayout(this);
        root.setPadding(32, 32, 32, 32);
        root.setBackgroundColor(Color.parseColor("#F5F5F5"));

        TextView titulo = new TextView(this);
        titulo.setId(View.generateViewId());
        titulo.setText("Bicicletas Doadas");
        titulo.setTextSize(22);
        titulo.setTypeface(null, Typeface.BOLD);
        titulo.setTextColor(Color.parseColor("#2E7D32"));
        titulo.setGravity(Gravity.CENTER);
        RelativeLayout.LayoutParams pTit = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        root.addView(titulo, pTit);

        LinearLayout areaBotoes = new LinearLayout(this);
        areaBotoes.setId(View.generateViewId());
        areaBotoes.setOrientation(LinearLayout.HORIZONTAL);
        RelativeLayout.LayoutParams pBot = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pBot.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        areaBotoes.setLayoutParams(pBot);

        Button btnVoltar = criarBotaoMenu("VOLTAR", Color.DKGRAY, v -> setContentView(tela5Dashboard));
        Button btnAdd = criarBotaoMenu("NOVA DOAÇÃO", Color.parseColor("#4CAF50"), v -> setContentView(tela2CadastroBike));

        LinearLayout.LayoutParams pFlex = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        pFlex.setMargins(4, 0, 4, 0);
        btnVoltar.setLayoutParams(pFlex);
        btnAdd.setLayoutParams(pFlex);
        areaBotoes.addView(btnVoltar);
        areaBotoes.addView(btnAdd);
        root.addView(areaBotoes);

        listViewBikes = new ListView(this);
        RelativeLayout.LayoutParams pList = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        pList.addRule(RelativeLayout.BELOW, titulo.getId());
        pList.addRule(RelativeLayout.ABOVE, areaBotoes.getId());
        pList.setMargins(0, 16, 0, 16);
        listViewBikes.setLayoutParams(pList);
        root.addView(listViewBikes);

        tela1Principal = root;
    }

    // TELA 2: Formulário de Cadastro da Bicicleta
    private void criarTela2CadastroBike() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(Color.WHITE);

        adicionarTituloTela(layout, "Cadastrar Bicicleta");

        Button btnFoto = criarBotaoMenu("TIRAR FOTO DA BIKE", Color.parseColor("#2196F3"), v -> {
            if (verificarECorrerPermissoes()) abrirCamera();
        });
        layout.addView(btnFoto);

        imgPreview = new ImageView(this);
        LinearLayout.LayoutParams pImg = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 350);
        pImg.setMargins(0, 16, 0, 16);
        imgPreview.setLayoutParams(pImg);
        imgPreview.setBackgroundColor(Color.parseColor("#E0E0E0"));
        imgPreview.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        layout.addView(imgPreview);

        editDescricao = new EditText(this);
        editDescricao.setHint("Descreva o estado da bicicleta para restauração...");
        editDescricao.setMinLines(3);
        editDescricao.setGravity(Gravity.TOP);
        layout.addView(editDescricao);

        Button btnSalvar = criarBotaoMenu("SALVAR DOAÇÃO", Color.parseColor("#4CAF50"), v -> {
            String desc = editDescricao.getText().toString().trim();
            if (desc.isEmpty()) {
                Toast.makeText(this, "Insira uma descrição.", Toast.LENGTH_SHORT).show();
                return;
            }
            db.inserirBicicleta(new Bicicleta(desc, caminhoFotoSalva));
            Toast.makeText(this, "Doação registrada!", Toast.LENGTH_SHORT).show();
            editDescricao.setText("");
            imgPreview.setImageBitmap(null);
            caminhoFotoSalva = "";
            atualizarLista();
            setContentView(tela1Principal);
        });
        layout.addView(btnSalvar);

        Button btnCancelar = criarBotaoMenu("CANCELAR", Color.RED, v -> setContentView(tela1Principal));
        layout.addView(btnCancelar);

        tela2CadastroBike = layout;
    }

    // TELA 3: Login de Usuários
    private void criarTela3Login() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 48, 48, 48);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        layout.setBackgroundColor(Color.parseColor("#E8F5E9"));

        TextView logo = new TextView(this);
        logo.setText("RECICLISMO");
        logo.setTextSize(32);
        logo.setTypeface(null, Typeface.BOLD);
        logo.setTextColor(Color.parseColor("#2E7D32"));
        logo.setGravity(Gravity.CENTER);
        logo.setPadding(0, 0, 0, 48);
        layout.addView(logo);

        EditText editUser = new EditText(this);
        editUser.setHint("E-mail ou Usuário");
        layout.addView(editUser);

        EditText editPass = new EditText(this);
        editPass.setHint("Senha");
        editPass.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(editPass);

        Button btnEntrar = criarBotaoMenu("ENTRAR", Color.parseColor("#4CAF50"), v -> setContentView(tela5Dashboard));
        layout.addView(btnEntrar);

        Button btnRegistrar = criarBotaoMenu("CRIAR NOVA CONTA", Color.TRANSPARENT, v -> setContentView(tela4CadastroUsuario));
        btnRegistrar.setTextColor(Color.parseColor("#2E7D32"));
        layout.addView(btnRegistrar);

        tela3Login = layout;
    }

    // TELA 4: Cadastro de Novo Usuário / Voluntário
    private void criarTela4CadastroUsuario() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(Color.WHITE);

        adicionarTituloTela(layout, "Cadastro de Voluntário");

        EditText nome = new EditText(this); nome.setHint("Nome Completo"); layout.addView(nome);
        EditText email = new EditText(this); email.setHint("E-mail"); layout.addView(email);
        EditText senha = new EditText(this); senha.setHint("Digite uma Senha"); layout.addView(senha);

        Button btnCadastrar = criarBotaoMenu("CONCLUIR CADASTRO", Color.parseColor("#4CAF50"), v -> {
            Toast.makeText(this, "Conta criada com sucesso!", Toast.LENGTH_SHORT).show();
            setContentView(tela3Login);
        });
        layout.addView(btnCadastrar);

        Button btnVoltar = criarBotaoMenu("VOLTAR PARA LOGIN", Color.DKGRAY, v -> setContentView(tela3Login));
        layout.addView(btnVoltar);

        tela4CadastroUsuario = layout;
    }

    // TELA 5: Painel de Controle (Dashboard do App - Hub Central de Navegação)
    private void criarTela5Dashboard() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(Color.parseColor("#F5F5F5"));

        adicionarTituloTela(layout, "Painel Geral de Controle");

        TextView cardMetas = new TextView(this);
        cardMetas.setText("Painel de Impacto Social:\n• Recebidas: 124 | • Arrumadas: 86\n• Entregues para Crianças: 62");
        cardMetas.setBackgroundColor(Color.parseColor("#C8E6C9"));
        cardMetas.setTextColor(Color.parseColor("#1B5E20"));
        cardMetas.setPadding(24, 24, 24, 24);
        cardMetas.setTextSize(16);
        layout.addView(cardMetas);

        TextView espaco = new TextView(this); espaco.setText("\nNavegação do Sistema:"); layout.addView(espaco);

        layout.addView(criarBotaoMenu("1. BANCO DE BIKES (DOADAS)", Color.parseColor("#2E7D32"), v -> {
            atualizarLista();
            setContentView(tela1Principal);
        }));
        layout.addView(criarBotaoMenu("2. OFICINA DE RESTAURAÇÃO", Color.parseColor("#2E7D32"), v -> setContentView(tela6Oficina)));
        layout.addView(criarBotaoMenu("3. MAPA DE DISTRIBUIÇÃO", Color.parseColor("#2E7D32"), v -> setContentView(tela7Distribuicao)));
        layout.addView(criarBotaoMenu("4. SOBRE O RECICLISMO", Color.parseColor("#2E7D32"), v -> setContentView(tela8Sobre)));
        layout.addView(criarBotaoMenu("5. PERGUNTAS FREQUENTES (FAQ)", Color.parseColor("#2E7D32"), v -> setContentView(tela9Faq)));
        layout.addView(criarBotaoMenu("6. CONFIGURAÇÕES DA CONTA", Color.parseColor("#2E7D32"), v -> setContentView(tela10Configuracoes)));
        layout.addView(criarBotaoMenu("LOGOUT (SAIR)", Color.RED, v -> setContentView(tela3Login)));

        scroll.addView(layout);
        tela5Dashboard = scroll;
    }

    // TELA 6: Oficina de Restauração (Gerenciamento de Reparos)
    private void criarTela6Oficina() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(Color.WHITE);

        adicionarTituloTela(layout, "Oficina de Triagem");

        TextView info = new TextView(this);
        info.setText("Status de Manutenção Ativa:\n\n" +
                "[ID #1024] Bike Caloi Infantil - Troca de Corrente\nStatus: Em reparo por Voluntário André\n\n" +
                "[ID #1023] Monark Aro 20 - Pintura e Pneus novos\nStatus: Aguardando Peças");
        info.setTextSize(15);
        info.setPadding(0, 0, 0, 32);
        layout.addView(info);

        Button btnAtualizar = criarBotaoMenu("MARCAR COMO REFORMADA", Color.parseColor("#4CAF50"), v ->
                Toast.makeText(this, "Status atualizado para Pronta para Entrega!", Toast.LENGTH_SHORT).show()
        );
        layout.addView(btnAtualizar);

        layout.addView(criarBotaoMenu("VOLTAR AO MENU", Color.DKGRAY, v -> setContentView(tela5Dashboard)));
        tela6Oficina = layout;
    }

    // TELA 7: Logística de Distribuição (Entregas para Crianças Carentes)
    private void criarTela7Distribuicao() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(Color.WHITE);

        adicionarTituloTela(layout, "Logística de Distribuição");

        EditText inst = new EditText(this); inst.setHint("Nome da Instituição ou Família Beneficiada"); layout.addView(inst);
        EditText qtd = new EditText(this); qtd.setHint("Quantidade de Bicicletas Destinadas"); layout.addView(qtd);

        Button btnAgendar = criarBotaoMenu("AGENDAR ENTREGA DAS BIKES", Color.parseColor("#FF9800"), v -> {
            Toast.makeText(this, "Cronograma de distribuição registrado!", Toast.LENGTH_SHORT).show();
            inst.setText(""); qtd.setText("");
            setContentView(tela5Dashboard);
        });
        layout.addView(btnAgendar);

        layout.addView(criarBotaoMenu("VOLTAR AO MENU", Color.DKGRAY, v -> setContentView(tela5Dashboard)));
        tela7Distribuicao = layout;
    }

    // TELA 8: Sobre o Projeto / Missão Institucional
    private void criarTela8Sobre() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(Color.WHITE);

        adicionarTituloTela(layout, "Sobre o Reciclismo");

        TextView textoMissao = new TextView(this);
        textoMissao.setText("Nossa Missão:\nTransformar sucata e bicicletas usadas em ferramentas de alegria, mobilidade e saúde para crianças em situação de vulnerabilidade social.\n\n" +
                "Como funciona:\n1. Doadores cadastram fotos das bikes pelo app.\n2. Nossa equipe recolhe e restaura na oficina.\n3. Entregamos em ações comunitárias organizadas.");
        textoMissao.setTextSize(16);
        textoMissao.setPadding(0, 0, 0, 32);
        layout.addView(textoMissao);

        layout.addView(criarBotaoMenu("VOLTAR AO MENU", Color.DKGRAY, v -> setContentView(tela5Dashboard)));
        tela8Sobre = layout;
    }

    // TELA 9: Central de Ajuda / FAQ
    private void criarTela9Faq() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(Color.WHITE);

        adicionarTituloTela(layout, "Perguntas Frequentes");

        String faqText = "P: Vocês buscam a bicicleta na minha residência?\nR: Sim! Agendamos a coleta após a triagem da foto.\n\n" +
                "P: Aceitam bicicletas infantis quebradas?\nR: Com certeza. Usamos as peças de uma para consertar outras.\n\n" +
                "P: Posso ser um mecânico voluntário?\nR: Sim, basta acessar o menu da oficina e se inscrever.";

        TextView tvFaq = new TextView(this);
        tvFaq.setText(faqText);
        tvFaq.setTextSize(15);
        tvFaq.setPadding(0, 0, 0, 24);
        layout.addView(tvFaq);

        layout.addView(criarBotaoMenu("VOLTAR AO MENU", Color.DKGRAY, v -> setContentView(tela5Dashboard)));
        scroll.addView(layout);
        tela9Faq = scroll;
    }

    // TELA 10: Configurações do Perfil de Usuário
    private void criarTela10Configuracoes() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(Color.WHITE);

        adicionarTituloTela(layout, "Configurações da Conta");

        EditText edNome = new EditText(this); edNome.setText("Mecânico Voluntário Padrão"); layout.addView(edNome);
        EditText edTel = new EditText(this); edTel.setHint("Telefone de Contato"); layout.addView(edTel);

        Button btnSalvarConfig = criarBotaoMenu("SALVAR ALTERAÇÕES", Color.parseColor("#4CAF50"), v -> {
            Toast.makeText(this, "Perfil atualizado!", Toast.LENGTH_SHORT).show();
            setContentView(tela5Dashboard);
        });
        layout.addView(btnSalvarConfig);

        layout.addView(criarBotaoMenu("VOLTAR AO MENU", Color.DKGRAY, v -> setContentView(tela5Dashboard)));
        tela10Configuracoes = layout;
    }

    // =========================================================================
    // LÓGICA DE PERMISSÕES E MÍDIA (API 23+)
    // =========================================================================

    private void atualizarLista() {
        List<Bicicleta> listaBikes = db.listarTodas();
        adapter = new BikeAdapter(this, listaBikes);
        listViewBikes.setAdapter(adapter);
    }

    private boolean verificarECorrerPermissoes() {
        int cameraPerm = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA);
        int storagePerm = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE);

        List<String> listaPermissoesNecessarias = new ArrayList<>();
        if (cameraPerm != PackageManager.PERMISSION_GRANTED) {
            listaPermissoesNecessarias.add(Manifest.permission.CAMERA);
        }
        if (storagePerm != PackageManager.PERMISSION_GRANTED) {
            listaPermissoesNecessarias.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }

        if (!listaPermissoesNecessarias.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    listaPermissoesNecessarias.toArray(new String[0]), PERMISSION_REQUEST_CODE);
            return false;
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean todasConcedidas = true;
            for (int resultado : grantResults) {
                if (resultado != PackageManager.PERMISSION_GRANTED) {
                    todasConcedidas = false;
                    break;
                }
            }
            if (todasConcedidas) {
                abrirCamera();
            } else {
                Toast.makeText(this, "Permissão negada para uso da câmera.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void abrirCamera() {
        Intent tomarFotoIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (tomarFotoIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(tomarFotoIntent, REQUEST_IMAGE_CAPTURE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK && data != null) {
            Bundle extras = data.getExtras();
            Bitmap imageBitmap = (Bitmap) extras.get("data");
            imgPreview.setImageBitmap(imageBitmap);
            salvarImagemLocal(imageBitmap);
        }
    }

    private void salvarImagemLocal(Bitmap bitmap) {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String nomeArquivo = "BIKE_" + timeStamp + ".jpg";
        File diretorio = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File arquivoImagem = new File(diretorio, nomeArquivo);

        try (FileOutputStream out = new FileOutputStream(arquivoImagem)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            caminhoFotoSalva = arquivoImagem.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ==========================================
    // CLASSES AUXILIARES INTERNAS (SQL E ADAPTER)
    // ==========================================

    public static class Bicicleta {
        private int id;
        private String descricao;
        private String caminhoFoto;

        public Bicicleta(int id, String descricao, String caminhoFoto) {
            this.id = id;
            this.descricao = descricao;
            this.caminhoFoto = caminhoFoto;
        }

        public Bicicleta(String descricao, String caminhoFoto) {
            this.descricao = descricao;
            this.caminhoFoto = caminhoFoto;
        }

        public int getId() { return id; }
        public String getDescricao() { return descricao; }
        public String getCaminhoFoto() { return caminhoFoto; }
    }

    public static class BancoDados extends SQLiteOpenHelper {
        private static final String NOME_BANCO = "reciclismo.db";
        private static final int VERSAO = 1;

        public BancoDados(Context context) {
            super(context, NOME_BANCO, null, VERSAO);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE bicicletas (id INTEGER PRIMARY KEY AUTOINCREMENT, descricao TEXT, foto TEXT)");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS bicicletas");
            onCreate(db);
        }

        public void inserirBicicleta(Bicicleta bike) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues valores = new ContentValues();
            valores.put("descricao", bike.getDescricao());
            valores.put("foto", bike.getCaminhoFoto());
            db.insert("bicicletas", null, valores);
            db.close();
        }

        public List<Bicicleta> listarTodas() {
            List<Bicicleta> lista = new ArrayList<>();
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT * FROM bicicletas ORDER BY id DESC", null);

            if (cursor.moveToFirst()) {
                do {
                    Bicicleta bike = new Bicicleta(cursor.getInt(0), cursor.getString(1), cursor.getString(2));
                    lista.add(bike);
                } while (cursor.moveToNext());
            }
            cursor.close();
            db.close();
            return lista;
        }
    }

    public static class BikeAdapter extends BaseAdapter {
        private Context context;
        private List<Bicicleta> lista;

        public BikeAdapter(Context context, List<Bicicleta> lista) {
            this.context = context;
            this.lista = lista;
        }

        @Override
        public int getCount() { return lista.size(); }
        @Override
        public Object getItem(int position) { return lista.get(position); }
        @Override
        public long getItemId(int position) { return lista.get(position).getId(); }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout itemLayout;
            if (convertView == null) {
                itemLayout = new LinearLayout(context);
                itemLayout.setOrientation(LinearLayout.HORIZONTAL);
                itemLayout.setPadding(16, 16, 16, 16);

                ImageView img = new ImageView(context);
                img.setId(View.generateViewId());
                img.setLayoutParams(new LinearLayout.LayoutParams(160, 160));
                img.setScaleType(ImageView.ScaleType.CENTER_CROP);
                img.setBackgroundColor(Color.LTGRAY);
                itemLayout.addView(img);

                TextView txt = new TextView(context);
                txt.setId(View.generateViewId());
                LinearLayout.LayoutParams txtParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                txtParams.gravity = Gravity.CENTER_VERTICAL;
                txtParams.setMargins(24, 0, 0, 0);
                txt.setLayoutParams(txtParams);
                txt.setTextSize(16);
                txt.setTextColor(Color.BLACK);
                itemLayout.addView(txt);
            } else {
                itemLayout = (LinearLayout) convertView;
            }

            Bicicleta bike = lista.get(position);
            ImageView img = (ImageView) itemLayout.getChildAt(0);
            TextView txt = (TextView) itemLayout.getChildAt(1);

            txt.setText(bike.getDescricao());

            if (bike.getCaminhoFoto() != null && !bike.getCaminhoFoto().isEmpty()) {
                File imgFile = new File(bike.getCaminhoFoto());
                if (imgFile.exists()) {
                    Bitmap myBitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                    img.setImageBitmap(myBitmap);
                }
            } else {
                img.setImageBitmap(null);
                img.setBackgroundColor(Color.parseColor("#CCCCCC"));
            }

            return itemLayout;
        }
    }
}