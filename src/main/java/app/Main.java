package app;

import dao.ProdutoDAO;
import model.Produto;
import spark.ModelAndView;

import java.util.HashMap;
import java.util.Map;

import static spark.Spark.*;

public class Main {

    public static void main(String[] args) {
        port(8080);
        staticFiles.location("/public"); // pasta para CSS/JS estáticos (opcional)

        ProdutoDAO dao = new ProdutoDAO();

        // ── LISTAR ──────────────────────────────────────────────
        get("/produtos", (req, res) -> {
            StringBuilder html = new StringBuilder(htmlHeader("Lista de Produtos"));
            html.append("<h2>Produtos Cadastrados</h2>");
            html.append("<a href='/produtos/novo'>+ Novo Produto</a><br><br>");
            html.append("<table border='1' cellpadding='6'>");
            html.append("<tr><th>ID</th><th>Nome</th><th>Descrição</th>"
                      + "<th>Preço</th><th>Qtd</th><th>Ações</th></tr>");

            for (Produto p : dao.listarTodos()) {
                html.append("<tr>")
                    .append("<td>").append(p.getId()).append("</td>")
                    .append("<td>").append(p.getNome()).append("</td>")
                    .append("<td>").append(p.getDescricao()).append("</td>")
                    .append("<td>R$ ").append(String.format("%.2f", p.getPreco())).append("</td>")
                    .append("<td>").append(p.getQuantidade()).append("</td>")
                    .append("<td>")
                    .append("<a href='/produtos/editar/").append(p.getId()).append("'>Editar</a> | ")
                    .append("<a href='/produtos/deletar/").append(p.getId())
                    .append("' onclick=\"return confirm('Confirmar exclusão?')\">Excluir</a>")
                    .append("</td></tr>");
            }
            html.append("</table>").append(htmlFooter());
            return html.toString();
        });

        // ── FORMULÁRIO NOVO ──────────────────────────────────────
        get("/produtos/novo", (req, res) -> {
            return htmlHeader("Novo Produto")
                + formProduto(null, "/produtos/salvar")
                + htmlFooter();
        });

        // ── SALVAR (INSERT) ──────────────────────────────────────
        post("/produtos/salvar", (req, res) -> {
            Produto p = new Produto();
            p.setNome(req.queryParams("nome"));
            p.setDescricao(req.queryParams("descricao"));
            p.setPreco(Double.parseDouble(req.queryParams("preco").replace(",", ".")));
            p.setQuantidade(Integer.parseInt(req.queryParams("quantidade")));
            dao.inserir(p);
            res.redirect("/produtos");
            return null;
        });

        // ── FORMULÁRIO EDITAR ────────────────────────────────────
        get("/produtos/editar/:id", (req, res) -> {
            int id = Integer.parseInt(req.params(":id"));
            Produto p = dao.buscarPorId(id);
            if (p == null) { res.redirect("/produtos"); return null; }
            return htmlHeader("Editar Produto")
                + formProduto(p, "/produtos/atualizar")
                + htmlFooter();
        });

        // ── ATUALIZAR (UPDATE) ───────────────────────────────────
        post("/produtos/atualizar", (req, res) -> {
            Produto p = new Produto();
            p.setId(Integer.parseInt(req.queryParams("id")));
            p.setNome(req.queryParams("nome"));
            p.setDescricao(req.queryParams("descricao"));
            p.setPreco(Double.parseDouble(req.queryParams("preco").replace(",", ".")));
            p.setQuantidade(Integer.parseInt(req.queryParams("quantidade")));
            dao.atualizar(p);
            res.redirect("/produtos");
            return null;
        });

        // ── DELETAR ──────────────────────────────────────────────
        get("/produtos/deletar/:id", (req, res) -> {
            dao.deletar(Integer.parseInt(req.params(":id")));
            res.redirect("/produtos");
            return null;
        });
    }

    // ── Helpers de HTML ─────────────────────────────────────────
    private static String htmlHeader(String titulo) {
        return "<!DOCTYPE html><html><head>"
            + "<meta charset='UTF-8'>"
            + "<title>" + titulo + "</title>"
            + "<style>"
            + "body{font-family:Arial,sans-serif;margin:30px;}"
            + "table{border-collapse:collapse;width:100%;}"
            + "th{background:#333;color:#fff;padding:8px;}"
            + "td{padding:6px;}"
            + "input,textarea{width:300px;padding:4px;margin:4px 0;}"
            + "button{padding:6px 16px;background:#007bff;color:#fff;border:none;cursor:pointer;}"
            + "</style></head><body>"
            + "<h1>" + titulo + "</h1>";
    }

    private static String htmlFooter() {
        return "</body></html>";
    }

    private static String formProduto(Produto p, String action) {
        String id        = p != null ? String.valueOf(p.getId())        : "";
        String nome      = p != null ? p.getNome()                      : "";
        String descricao = p != null ? p.getDescricao()                 : "";
        String preco     = p != null ? String.format("%.2f", p.getPreco()) : "";
        String qtd       = p != null ? String.valueOf(p.getQuantidade()) : "";

        return "<form method='post' action='" + action + "'>"
            + "<input type='hidden' name='id' value='" + id + "'>"
            + "<label>Nome:</label><br>"
            + "<input type='text' name='nome' value='" + nome + "' required><br>"
            + "<label>Descrição:</label><br>"
            + "<textarea name='descricao'>" + descricao + "</textarea><br>"
            + "<label>Preço (R$):</label><br>"
            + "<input type='text' name='preco' value='" + preco + "' required><br>"
            + "<label>Quantidade:</label><br>"
            + "<input type='number' name='quantidade' value='" + qtd + "' required><br><br>"
            + "<button type='submit'>Salvar</button> "
            + "<a href='/produtos'>Cancelar</a>"
            + "</form>";
    }
}