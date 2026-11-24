## JavaStringBytesReaderCheck

Encoding a `String` to bytes and wrapping them in a `ByteArrayInputStream` only to hand the stream to a consumer that decodes it again costs a copy and a charset round trip. When the consumer also takes a `Reader` or a `String`, pass the `String` through `UnsyncStringReader` or the `String` overload instead.

The check reports a `new ByteArrayInputStream` or `new UnsyncByteArrayInputStream` whose argument is a `String`'s `getBytes` result, or a local `byte[]` assigned from one, when the stream is passed, either directly or through a local variable, to one of these calls, matched by the number of arguments so that only overloads with a `Reader` or `String` counterpart are reported:

- `new InputSource(InputStream)`
- `new StreamSource(InputStream)` and `new StreamSource(InputStream, String)`
- `Jalopy.setInput(InputStream, String)`
- `Json.createParser(InputStream)`, `Json.createReader(InputStream)`, `JsonProvider.createParser(InputStream)` and `JsonProvider.createReader(InputStream)`
- `PortletResponseUtil.write(MimeResponse, InputStream)`
- `PropertiesUtil.load(InputStream, String)`
- `SAXReader.read`, `SAXReaderUtil.read` and `UnsecureSAXReaderUtil.read` with one or two arguments
- `WorkflowModelParser.parse(InputStream)` and `WorkflowModelParser.parse(long, InputStream)`

Consumers that only take an `InputStream` are not reported.

### Example

Incorrect:

```java
Document document = saxReader.read(
    new UnsyncByteArrayInputStream(content.getBytes(StringPool.UTF8)));
```

Correct:

```java
Document document = saxReader.read(new UnsyncStringReader(content));
```