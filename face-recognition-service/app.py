import face_recognition
import numpy as np
import os
import argparse
import sys

# Directorio para almacenar las imágenes de los rostros registrados
ENCODINGS_DIR = 'encodings'
if not os.path.exists(ENCODINGS_DIR):
    os.makedirs(ENCODINGS_DIR)

def enroll_face(image_path, employee_id):
    """Registra el rostro de un empleado."""
    try:
        image = face_recognition.load_image_file(image_path)
        encodings = face_recognition.face_encodings(image)

        if len(encodings) > 0:
            encoding = encodings[0]
            encoding_path = os.path.join(ENCODINGS_DIR, f'{employee_id}.npy')
            np.save(encoding_path, encoding)
            print(f"Success: Rostro para el empleado {employee_id} registrado exitosamente.")
        else:
            print("Error: No se pudo detectar un rostro en la imagen.", file=sys.stderr)
            sys.exit(1)
    except Exception as e:
        print(f"Error: {e}", file=sys.stderr)
        sys.exit(1)


def recognize_face(image_path):
    """Reconoce un rostro y devuelve el ID del empleado."""
    try:
        image = face_recognition.load_image_file(image_path)
        unknown_encodings = face_recognition.face_encodings(image)

        if len(unknown_encodings) > 0:
            unknown_encoding = unknown_encodings[0]
            
            known_encodings = []
            employee_ids = []

            for encoding_file in os.listdir(ENCODINGS_DIR):
                employee_id = os.path.splitext(encoding_file)[0]
                encoding = np.load(os.path.join(ENCODINGS_DIR, encoding_file))
                known_encodings.append(encoding)
                employee_ids.append(employee_id)

            if not known_encodings:
                print("Error: No hay rostros registrados para comparar.", file=sys.stderr)
                sys.exit(1)

            matches = face_recognition.compare_faces(known_encodings, unknown_encoding)
            
            if True in matches:
                first_match_index = matches.index(True)
                employee_id = employee_ids[first_match_index]
                print(employee_id) # Salida exitosa es solo el ID
            else:
                print("Error: No se reconoció a ningún empleado.", file=sys.stderr)
                sys.exit(1)
        else:
            print("Error: No se pudo detectar un rostro en la imagen.", file=sys.stderr)
            sys.exit(1)
    except Exception as e:
        print(f"Error: {e}", file=sys.stderr)
        sys.exit(1)

if __name__ == '__main__':
    parser = argparse.ArgumentParser(description='Reconocimiento facial de empleados.')
    subparsers = parser.add_subparsers(dest='command', required=True)

    # Comando para registrar un rostro
    parser_enroll = subparsers.add_parser('enroll', help='Registra un nuevo rostro.')
    parser_enroll.add_argument('--image', type=str, required=True, help='Ruta de la imagen a registrar.')
    parser_enroll.add_argument('--employeeId', type=str, required=True, help='ID del empleado.')

    # Comando para reconocer un rostro
    parser_recognize = subparsers.add_parser('recognize', help='Reconoce un rostro.')
    parser_recognize.add_argument('--image', type=str, required=True, help='Ruta de la imagen a reconocer.')

    args = parser.parse_args()

    if args.command == 'enroll':
        enroll_face(args.image, args.employeeId)
    elif args.command == 'recognize':
        recognize_face(args.image)
