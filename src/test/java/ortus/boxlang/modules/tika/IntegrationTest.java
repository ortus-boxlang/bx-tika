/**
 * [BoxLang]
 *
 * Copyright [2023] [Ortus Solutions, Corp]
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with the
 * License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on an "AS IS"
 * BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the specific language
 * governing permissions and limitations under the License.
 */
package ortus.boxlang.modules.tika;

import static com.google.common.truth.Truth.assertThat;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * This loads the module and runs an integration test on the module.
 */
public class IntegrationTest extends BaseIntegrationTest {

	@DisplayName( "Test the module loads in BoxLang" )
	@Test
	public void testModuleLoads() {
		// Given

		// Then
		assertThat( moduleService.getRegistry().containsKey( moduleName ) ).isTrue();

		// Verify things got registered
		// assertThat( datasourceService.hasDriver( Key.of( "derby" ) ) ).isTrue();

		// Register a named datasource
		// runtime.getConfiguration().runtime.datasources.put(
		// Key.of( "derby" ),
		// DatasourceConfig.fromStruct( Struct.of(
		// "name", "derby",
		// "driver", "derby",
		// "properties", Struct.of(
		// "database", "testDB",
		// "protocol", "memory"
		// )
		// ) )
		// );

		// @formatter:off
		runtime.executeSource(
		    """
			// Testing code here
			""",
		    context
		);
		// @formatter:on

		// Asserts here

	}

	@DisplayName( "Test strict MIME detection supports HTTP URLs" )
	@Test
	public void testStrictModeHttpUrl() throws Exception {
		try ( ServerSocket server = new ServerSocket( 0 ) ) {
			int		port		= server.getLocalPort();
			Thread	responder	= new Thread( () -> respond( server, "Hello from Tika" ) );
			responder.setDaemon( true );
			responder.start();

			runtime.executeSource(
			    "result = fileGetMimeType( \"http://127.0.0.1:" + port + "/file.txt\", true );",
			    context
			);

			responder.join( 5000 );
			assertThat( variables.get( result ) ).isEqualTo( "text/plain" );
		}
	}

	private void respond( ServerSocket server, String body ) {
		try ( Socket socket = server.accept() ) {
			byte[]	payload	= body.getBytes( StandardCharsets.UTF_8 );
			String	headers	= "HTTP/1.1 200 OK\r\n"
			    + "Content-Type: text/plain\r\n"
			    + "Content-Length: " + payload.length + "\r\n"
			    + "Connection: close\r\n\r\n";
			socket.getOutputStream().write( headers.getBytes( StandardCharsets.US_ASCII ) );
			socket.getOutputStream().write( payload );
			socket.getOutputStream().flush();
		} catch ( IOException e ) {
			// Ignore client disconnects.
		}
	}
}
