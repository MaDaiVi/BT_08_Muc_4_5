
package vn.iotstar.graphql;

import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class GraphQLController {

	@QueryMapping
	public String ping() {
		return "GraphQL is working!";
	}
}
