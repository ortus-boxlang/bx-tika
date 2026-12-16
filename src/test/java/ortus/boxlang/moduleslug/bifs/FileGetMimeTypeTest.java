package ortus.boxlang.moduleslug.bifs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ortus.boxlang.moduleslug.BaseIntegrationTest;
import ortus.boxlang.runtime.scopes.ArgumentsScope;
import ortus.boxlang.runtime.scopes.Key;
import ortus.boxlang.runtime.types.exceptions.BoxRuntimeException;

public class FileGetMimeTypeTest extends BaseIntegrationTest {

	@TempDir
	Path directory;

	@Test
	public void detectsContentsInsteadOfExtension() throws IOException {
		Path file = directory.resolve( "image.txt" );
		Files.write( file, Base64.getDecoder().decode(
		    "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/a9sAAAAASUVORK5CYII=" ) );
		variables.put( Key.file, file.toString() );

		runtime.executeSource( "result = fileGetMimeType( file )", context );
		assertEquals( "image/png", variables.get( result ) );

		runtime.executeSource( "result = fileGetMimeType( file=file, strict=true )", context );
		assertEquals( "image/png", variables.get( result ) );

		runtime.executeSource( "result = fileGetMimeType( file, false )", context );
		assertEquals( "text/plain", variables.get( result ) );

		variables.put( Key.file, file.toFile() );
		runtime.executeSource( "result = fileGetMimeType( file, true )", context );
		assertEquals( "image/png", variables.get( result ) );
	}

	@Test
	public void nonStrictUsesCoreBehavior() throws IOException {
		Path file = directory.resolve( "missing.txt" );
		variables.put( Key.file, file.toString() );
		ArgumentsScope arguments = new ArgumentsScope();
		arguments.put( Key.file, file.toString() );
		arguments.put( Key.strict, false );
		Object expected = new ortus.boxlang.runtime.bifs.global.io.FileGetMimeType()._invoke( context, arguments );

		runtime.executeSource( "result = fileGetMimeType( file, false )", context );
		assertEquals( expected, variables.get( result ) );
	}

	@Test
	public void strictRetainsCoreValidation() throws IOException {
		Path empty = Files.createFile( directory.resolve( "empty.txt" ) );
		for ( String path : new String[] { empty.toString(), directory.resolve( "missing.txt" ).toString(), "https://example.com/file.txt" } ) {
			variables.put( Key.file, path );
			assertThrows( BoxRuntimeException.class, () -> runtime.executeSource( "fileGetMimeType( file, true )", context ) );
		}
	}
}
