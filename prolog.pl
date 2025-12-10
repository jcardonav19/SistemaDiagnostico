% Se declara el predicado enfermedad/3 como dinámico porque
% los hechos se cargan desde la base de datos en tiempo de ejecución.
:- dynamic enfermedad/3.

% Se declara el predicado categoria/2 como dinámico para poder
% asociar categorías a las enfermedades desde la base de datos.
:- dynamic categoria/2.

% ------------------------------------------------------------
% coincide/3
% ------------------------------------------------------------
% Verdadero si TODOS los síntomas de la enfermedad están
% contenidos dentro de los síntomas reportados por el usuario.
%
% Se usa para detectar una coincidencia exacta o completa.
% ------------------------------------------------------------
coincide_sintomas(SintomasUsuario, Nombre, Recomendacion) :-
    enfermedad(Nombre, ListaSintomas, Recomendacion),
    forall(member(S, ListaSintomas), member(S, SintomasUsuario)).


% ------------------------------------------------------------
% diagnostico/3
% ------------------------------------------------------------
% Devuelve una enfermedad que coincide con AL MENOS UN
% síntoma ingresado por el usuario.
%
% ------------------------------------------------------------
diagnostico(SintomasUsuario, Nombre, Recomendacion) :-
    enfermedad(Nombre, ListaSintomas, Recomendacion),
    member(Sintoma, SintomasUsuario),
    member(Sintoma, ListaSintomas).



% ------------------------------------------------------------
% diagnostico_categoria/4
% ------------------------------------------------------------
% Devuelve las enfermedades que pertenecen a una categoría
% específica
%
% También retorna su lista de síntomas y su recomendación.
% ------------------------------------------------------------
diagnostico_categoria(Categoria, Nombre, ListaSintomas, Recomendacion) :-
    categoria(Nombre, Categoria),
    enfermedad(Nombre, ListaSintomas, Recomendacion).


% ------------------------------------------------------------
% recomendacion/2
% ------------------------------------------------------------
% Devuelve la recomendación asociada a una enfermedad específica.
% ------------------------------------------------------------
recomendacion(Nombre, Recomendacion) :-
    enfermedad(Nombre, _ListaSintomas, Recomendacion).