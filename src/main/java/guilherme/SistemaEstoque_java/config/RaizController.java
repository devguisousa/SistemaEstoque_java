package guilherme.SistemaEstoque_java.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RaizController {

    @GetMapping("/")
    public String redirecionarParaDocumentacao() {
        return "redirect:/swagger-ui/index.html";
    }
}
