#version 120

uniform sampler2D DiffuseSampler;

varying vec2 texCoord;

uniform float Intensity;

float contrast(float x, float a) {
	return clamp(a * (x - 0.5) + 0.5, 0.0, 1.0);
}

void main() {
	vec4 diffuseColor = texture2D(DiffuseSampler, texCoord);

	float strength = max(Intensity, 0.0);
	float avg = (diffuseColor.r + diffuseColor.g + diffuseColor.b) / 3.0;
	float red = 240.0 / 255.0;
	vec4 desatColor = vec4(avg, avg * red, avg * red, diffuseColor.a);
	vec4 mixColor = mix(diffuseColor, desatColor, clamp(strength, 0.0, 1.0) * 0.95);
	vec4 outColor = vec4(
		contrast(mixColor.r, strength + 1.0),
		contrast(mixColor.g, strength + 1.0),
		contrast(mixColor.b, strength + 1.0),
		mixColor.a
	);

	gl_FragColor = outColor;
}
