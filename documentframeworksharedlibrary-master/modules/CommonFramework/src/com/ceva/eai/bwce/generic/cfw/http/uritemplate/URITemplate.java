package  com.ceva.eai.bwce.generic.cfw.http.uritemplate;

import java.util.HashMap;
import java.util.Map;

import com.ceva.eai.bwce.generic.cfw.http.uritemplate.parser.Node;
import com.ceva.eai.bwce.generic.cfw.http.uritemplate.parser.URITemplateParser;

public class URITemplate {

    private final Node syntaxTree;
    private final boolean allowOptionalQuery;

    public URITemplate(String template) throws URITemplateException {
        if (!"/".equals(template) && template.endsWith("/")) {
            template = template.substring(0, template.length() - 1);
        }
        URITemplateParser parser = new URITemplateParser();
        syntaxTree = parser.parse(template);
        allowOptionalQuery = !syntaxTree.hasQueryTemplate();
    }

    public boolean matches(String uri, Map<String, String> variables) {

        int matchLength = syntaxTree.matchAll(uri, variables);
        if (matchLength == uri.length()) {
            return true;
        }
        // The following logic was put in to support ESBJAVA-4260
        // If the pattern do not contain a query segment we would accept optional query parameters
        return allowOptionalQuery && matchLength > 0 && '?' == uri.charAt(matchLength);
    }
        
    public Map<String,String> matches(String uri) {
		Map<String, String> variables = new HashMap<>();
        this.matches(uri, variables);
        return variables;
    }    

    /* public static void main(String[] args) throws Exception {
        String template = "/customers/{customerid}?type={customerType}";
        String uri = "/customers/123";
        
        URITemplate uritmpl = new URITemplate(template);
        Map<String,String> vars = new HashMap<>();
        uritmpl.matches(uri, vars);
        System.out.println(vars);

    }*/
}
