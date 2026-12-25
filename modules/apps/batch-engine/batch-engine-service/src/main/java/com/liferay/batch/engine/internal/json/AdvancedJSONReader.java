/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.batch.engine.internal.json;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * @author Igor Beslic
 */
public class AdvancedJSONReader<T> {

	public AdvancedJSONReader(InputStream inputStream) throws IOException {
		_jsonParser = _objectMapper.createParser(inputStream);

		_jsonParser.nextToken();
	}

	public T getObject(String name, Class<T> clazz) throws IOException {
		_readUntil(JsonToken.START_OBJECT, name);

		return _jsonParser.readValueAs(clazz);
	}

	public boolean hasKey(String name) throws IOException {
		while (_jsonParser.nextToken() == JsonToken.FIELD_NAME) {
			_jsonParser.nextToken();

			if (name.equals(_jsonParser.currentName())) {
				return true;
			}

			_jsonParser.skipChildren();
		}

		return false;
	}

	public void transferJSONArray(String name, OutputStream outputStream)
		throws IOException {

		_readUntil(JsonToken.START_ARRAY, name);

		try (JsonGenerator jsonGenerator = _objectMapper.createGenerator(
				outputStream)) {

			jsonGenerator.copyCurrentStructure(_jsonParser);
		}
	}

	private void _readUntil(JsonToken jsonToken, String name)
		throws IOException {

		if (!hasKey(name) || (_jsonParser.currentToken() != jsonToken)) {
			throw new IllegalStateException("Unable to find property " + name);
		}
	}

	private static final ObjectMapper _objectMapper = new ObjectMapper();

	private final JsonParser _jsonParser;

}