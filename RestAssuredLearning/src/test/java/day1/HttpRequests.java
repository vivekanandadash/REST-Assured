package day1;

import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;
import static io.restassured.matcher.RestAssuredMatchers.*;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;


//given() - here we mention the prerequisites
//content type ,set cookies , add auth , add param ,set headers info etc...

//when() - here basically mention about the request type
//get,post,put,delete request

//then() - here we validate the response 
//validate status code , extract response , extract headers cookies and response body etc...

public class HttpRequests { 
	
	int id;
	
//	Get the users Data
	@Test (priority=1)
	void getUsers() {
		
	     given()
	     
	     .when()
	          .get("https://reqres.in/api/users?page=2")
	     
	     .then()
	          .statusCode(200)
	          .body("page",equalTo(2))
		      .log().all();
		
		
	}
//	post the users Data
	@Test(priority = 2)
	void createUser()
	{
		HashMap<String,String> data = new HashMap<String, String>();
		data.put("name","vivek");
		data.put("job", "software Engineer");
		
		id = given()
		.contentType("application/json")
		.body(data)
		
		.when()
		.post("https://reqres.in/api/users")
		.jsonPath().getInt("id");
		
//		.then()
//		.statusCode(201)
//		.log().all();
		
	}
//	update the users Data
	@Test(priority = 3 ,dependsOnMethods = {"createUser"})
	void updateUser()
	{
		HashMap<String,String> data = new HashMap<String, String>();
		data.put("name","gudulu");
		data.put("job", "software Engineer");
		
		given()
		.contentType("application/json")
		.body(data)
		
		.when()
		.put("https://reqres.in/api/users/"+id)

		
		.then()
		.statusCode(200)
		.log().all();
		
	}
//	Delete users Data
	@Test(priority = 4)
	 void deleteUser() {
		 
		given()
		
		.when()
		.delete("https://reqres.in/api/users/"+id)
		
		.then()
		.statusCode(204);
	 }
	

}
