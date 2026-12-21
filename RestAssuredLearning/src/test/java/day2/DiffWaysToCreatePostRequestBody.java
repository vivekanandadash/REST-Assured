package day2;

import org.json.JSONObject;
import org.json.JSONTokener;
import org.testng.annotations.Test;

import com.google.gson.JsonObject;

import io.restassured.response.Response;

import static io.restassured.RestAssured.*;
import static io.restassured.matcher.RestAssuredMatchers.*;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.HashMap;
/*
Different ways to create POST request body
1) Post request body using Hashmap
2) Post request body creation using using Org.JSON
3) Post request body creation using POJO class
4) Post request using external json file data
*/

public class DiffWaysToCreatePostRequestBody {
	
	int id;
	

//	1) Post request body using Hashmap
	
//	@Test(priority = 1)
	void testPostUsingHashMap() 
	{
		HashMap data = new HashMap();
		
		data.put("name", "Madhaba");
		data.put("age", 21);
		data.put("email", "madhaba@gmail.com");
		
		String courseArr[] = {"C","C++"};
		data.put("course", courseArr);
		
		
        Response response = 				
		 given()
		.contentType("application/json")
		.body(data)
		
		.when()
		 .post("http://127.0.0.1:3000/students");
		 
		   // Extract ID
	        id = response.jsonPath().getInt("id");
		 
		response.then()
		 .statusCode(201)
		 .body("name", equalTo("Madhaba"))
		 .body("age", equalTo(21))
		 .body("email",equalTo("madhaba@gmail.com"))
		 .body("course[0]",equalTo("C"))
		 .body("course[1]", equalTo("C++"))
		 .header("Content-Type","application/json; charset=utf-8")
		 .log().all();
		 
		 
	}
	
	
//	Deleting student record
	
//	@Test(priority = 2)
	void testDelete() {
		
		given()
		
		.when()
		.delete("http://127.0.0.1:3000/students/"+id)
		
		.then()
		.statusCode(200);

		
	}
	
//	2) Post request body creation using using Org.JSON
//	@Test(priority = 1)
	void testPostUsingOrgJSON() 
	{
		JSONObject data = new JSONObject();
		
		data.put("name", "Madhaba");
		data.put("age", 21);
		data.put("email", "madhaba@gmail.com");
		
		String courseArr[] = {"C","C++"};
		data.put("course", courseArr);
		
		
        Response response = 				
		 given()
		.contentType("application/json")
		.body(data.toString())
		
		.when()
		 .post("http://127.0.0.1:3000/students");
		 
		   // Extract ID
	        id = response.jsonPath().getInt("id");
		 
		response.then()
		 .statusCode(201)
		 .body("name",equalTo("Madhaba"))
		 .body("age", equalTo(21))
		 .body("email",equalTo("madhaba@gmail.com"))
		 .body("course[0]",equalTo("C"))
		 .body("course[1]", equalTo("C++"))
		 .header("Content-Type","application/json; charset=utf-8")
		 .log().all();
		 
		 
	}
	
//	@Test(priority = 2)
	void testDeletefOrgJSON() {
		
		given()
		
		.when()
		.delete("http://127.0.0.1:3000/students/"+id)
		
		.then()
		.statusCode(200);

		
	}
	
	
//	3) Post request body creation using using POJO
//	@Test(priority = 1)
	void testPostUsingPOJO() 
	{
		Pojo_PostRequest data = new Pojo_PostRequest();
		
		data.setName("Rakesh");
		data.setAge(21);
		data.setEmail("rakesh@gmail.com");
		
		String courseArr[] = {"C","C++"};
		
		data.setCourse(courseArr);

		
        Response response = 				
		 given()
		.contentType("application/json")
		.body(data)
		
		.when()
		 .post("http://127.0.0.1:3000/students");
		 
		   // Extract ID
	        id = response.jsonPath().getInt("id");
		 
		response.then()
		 .statusCode(201)
		 .body("name",equalTo("Rakesh"))
		 .body("age", equalTo(21))
		 .body("email",equalTo("rakesh@gmail.com"))
		 .body("course[0]",equalTo("C"))
		 .body("course[1]", equalTo("C++"))
		 .header("Content-Type","application/json; charset=utf-8")
		 .log().all();
		 
		 
	}
	
//	@Test(priority = 2)
	void testDeletefPOJO() {
		
		given()
		
		.when()
		.delete("http://127.0.0.1:3000/students/"+id)
		
		.then()
		.statusCode(200);

		
	}
	
	
//	4) Post request body creation using using POJO
	@Test(priority = 1)
	void testPostUsingExternalJsonFile() throws FileNotFoundException 
	{
		File f = new File(".\\studentData.json");
		FileReader fr = new FileReader(f);
	    JSONTokener jt = new JSONTokener(fr);
	    JSONObject data = new JSONObject(jt);
		
		
        Response response = 				
		 given()
		.contentType("application/json")
		.body(data.toString())
		
		.when()
		 .post("http://127.0.0.1:3000/students");
		 
		   // Extract ID
	        id = response.jsonPath().getInt("id");
		 
		response.then()
		 .statusCode(201)
		 .body("name",equalTo("charlie Mungar"))
		 .body("age", equalTo(39))
		 .body("email",equalTo("charliem@example.com"))
		 .body("course[0]",equalTo("Computer Science and engineering"))
		 .body("course[1]", equalTo("Data Science"))
		 .header("Content-Type","application/json; charset=utf-8")
		 .log().all();
		 
		 
	}
	
	@Test(priority = 2)
	void testDeletefExternalJsonFile() {
		
		given()
		
		.when()
		.delete("http://127.0.0.1:3000/students/"+id)
		
		.then()
		.statusCode(200);

		
	}
	
	
	
	
}
